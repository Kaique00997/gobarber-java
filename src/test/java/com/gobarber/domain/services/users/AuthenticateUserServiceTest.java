package com.gobarber.domain.services.users;

import static com.gobarber.shared.constants.CoreConstants.DEFAULT_HASH_ITERATIONS;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.core.adapters.implementations.HashAdapter;
import com.gobarber.core.adapters.implementations.TokenAdapter;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidCredentialsError;
import com.gobarber.inmemory.InMemoryUserRepository;

class AuthenticateUserServiceTest {
  private record SutOutput(AuthenticateUserService sut, InMemoryUserRepository usersRepository, HashAdapter hashAdapter,
      TokenAdapter tokenAdapter) {}

  private final String name = "John Doe";
  private final String email = "john@doe.com";
  private final String password = "johndoe";
  private final String location = "Belém";

  private SutOutput env;

  // 1. Sets up a clean environment in memory
  private SutOutput makeSut() {
    var usersRepository = new InMemoryUserRepository();
    var hashAdapter = new HashAdapter(DEFAULT_HASH_ITERATIONS);
    var tokenAdapter = new TokenAdapter();

    var sut = new AuthenticateUserService(usersRepository, hashAdapter, tokenAdapter);

    return new SutOutput(sut, usersRepository, hashAdapter, tokenAdapter);
  }

  // 2. Run it before each test (open and close it right here)
  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  // 3. Auxiliary method for simulating a registered user
  private User registerUser() {
    var userOrError = new User.Factory().create(new User.CreateProps(name, email, password, location));

    User validUser = ((Either.Right<AppError, User>) userOrError).value();
    validUser.password = env.hashAdapter().generateHash(password);

    return env.usersRepository().save(validUser);
  }

  // 4. Scenario 1: Successful login
  @Test
  void shouldBeAbleToAuthenticateUser() {
    var savedUser = registerUser();

    var response = env.sut().handle(new AuthenticateUserService.Request(email, password));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, AuthenticateUserService.Response>) response).value();

    assertNotNull(data);
    assertEquals(savedUser.getId(), data.output().id());
    assertEquals(email, data.output().email());
    assertNotNull(data);
    assertEquals(savedUser.getId(), data.output().id());
    assertEquals(email, data.output().email());
    assertEquals(name, data.output().name());
    assertEquals(location, data.output().location());

    var verifiedUserId = env.tokenAdapter().verifyToken(data.token());

    assertTrue(verifiedUserId.isPresent());
    assertEquals(savedUser.getId(), verifiedUserId.get());
  }

  // 5. Scenario 2: Email not found
  @Test
  void shouldNotAuthenticateWithNonExistentEmail() {
    var response = env.sut().handle(new AuthenticateUserService.Request("naoexiste@doe.com", password));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, AuthenticateUserService.Response> left) {
      assertInstanceOf(InvalidCredentialsError.class, left.value());
      assertEquals(InvalidCredentialsError.invalidCredentials().getMessage(), left.value().getMessage());
    }
  }

  // 6. Scenario 3: Incorrect password
  @Test
  void shouldNotAuthenticateWithWrongPassword() {
    registerUser();

    var response = env.sut().handle(new AuthenticateUserService.Request(email, "senha-errada"));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, AuthenticateUserService.Response> left) {
      assertInstanceOf(InvalidCredentialsError.class, left.value());
      assertEquals(InvalidCredentialsError.invalidCredentials().getMessage(), left.value().getMessage());
    }
  }
}
