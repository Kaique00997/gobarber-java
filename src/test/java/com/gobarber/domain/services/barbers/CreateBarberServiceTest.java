package com.gobarber.domain.services.barbers;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.domain.usecases.BarbersUsecase;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class CreateBarberServiceTest extends BaseTest<CreateBarberService> {
  private record SutOutput(CreateBarberService sut, InMemoryBarberRepository barbersRepository,
      InMemoryUserRepository usersRepository) {}

  private final User.Factory userFactory = new User.Factory();

  private SutOutput makeSut() {
    var barbersRepository = new InMemoryBarberRepository();
    var usersRepository = new InMemoryUserRepository();
    var barbersUsecase = new BarbersUsecase(barbersRepository, usersRepository);

    this.sut = new CreateBarberService(barbersRepository, barbersUsecase);

    return new SutOutput(this.sut, barbersRepository, usersRepository);
  }

  private SutOutput env;

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  private User registerUser() {
    var userOrError = userFactory.create(new User.CreateProps(name, email, password, location, null));
    var user = ((Either.Right<AppError, User>) userOrError).value();
    return env.usersRepository().save(user);
  }

  @Test
  void shouldBeAbleToCreateANewBarber() {
    var user = registerUser();

    var response = env.sut()
        .handle(new CreateBarberService.Request(barberName, barberLocation, description, openAtNight, false,
            user.getId()));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, CreateBarberService.Response>) response).value();

    assertNotNull(data);
    assertNotNull(data.output().id());
    assertEquals(barberName, data.output().name());
    assertEquals(barberLocation, data.output().location());
    assertEquals(description, data.output().description());
    assertTrue(data.output().openAtNight());
    assertFalse(data.output().openOnWeekends());
    assertEquals(user.getId(), data.output().userId());
    assertEquals(1, env.barbersRepository().items.size());
  }

  @Test
  void shouldTrimLocationAndDescriptionWhenCreatingBarber() {
    var user = registerUser();

    var response = env.sut().handle(
        new CreateBarberService.Request(barberName, "  " + barberLocation + "  ", "  " + description + "  ",
            openAtNight, openOnWeekends, user.getId()));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, CreateBarberService.Response>) response).value();

    assertEquals(barberLocation, data.output().location());
    assertEquals(description, data.output().description());
  }

  @Test
  void shouldDefaultNullDescriptionToEmptyStringWhenCreatingBarber() {
    var user = registerUser();

    var response = env.sut()
        .handle(new CreateBarberService.Request(barberName, barberLocation, null, false, false, user.getId()));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, CreateBarberService.Response>) response).value();

    assertEquals("", data.output().description());
    assertFalse(data.output().openAtNight());
    assertFalse(data.output().openOnWeekends());
  }

  @Test
  void shouldNotCreateBarberWhenUserIdIsBlank() {
    var error = assertThrows(UserRepositoryError.class, () -> {
      env.sut()
          .handle(new CreateBarberService.Request(barberName, barberLocation, description, openAtNight, openOnWeekends,
              "   "));
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, error.reason);
    assertTrue(env.barbersRepository().items.isEmpty());
  }

  @Test
  void shouldNotCreateBarberWhenUserDoesNotExist() {
    var error = assertThrows(UserRepositoryError.class, () -> {
      env.sut()
          .handle(new CreateBarberService.Request(barberName, barberLocation, description, openAtNight, openOnWeekends,
              "invalid-id"));
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(UserRepositoryError.notFound("invalid-id").getMessage(), error.getMessage());
    assertTrue(env.barbersRepository().items.isEmpty());
  }

  @Test
  void shouldNotCreateBarberWhenUserIsAlreadyABarber() {
    var user = registerUser();
    var request = new CreateBarberService.Request(barberName, barberLocation, description, openAtNight, openOnWeekends,
        user.getId());

    env.sut().handle(request);

    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().handle(request);
    });

    assertEquals(BarberRepositoryError.Reason.ALREADY_EXISTS, error.reason);
    assertEquals(BarberRepositoryError.alreadyExistsByUserId(user.getId()).getMessage(), error.getMessage());
  }

  @Test
  void shouldReturnLeftWhenBarberNameIsInvalid() {
    var user = registerUser();

    var response = env.sut()
        .handle(new CreateBarberService.Request(invalidName, barberLocation, description, openAtNight, openOnWeekends,
            user.getId()));

    assertTrue(response.isLeft());
    assertTrue(env.barbersRepository().items.isEmpty());

    if (response instanceof Either.Left<AppError, CreateBarberService.Response> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }
}
