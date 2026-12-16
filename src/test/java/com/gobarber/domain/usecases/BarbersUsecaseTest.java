package com.gobarber.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class BarbersUsecaseTest extends BaseTest<BarbersUsecase> {
  private record SutOutput(BarbersUsecase sut, InMemoryBarberRepository barbersRepository,
      InMemoryUserRepository usersRepository) {}

  private final Barber.Factory barberFactory = new Barber.Factory();
  private final User.Factory userFactory = new User.Factory();

  private SutOutput makeSut() {
    var barbersRepository = new InMemoryBarberRepository();
    var usersRepository = new InMemoryUserRepository();
    this.sut = new BarbersUsecase(barbersRepository, usersRepository);

    return new SutOutput(this.sut, barbersRepository, usersRepository);
  }

  private SutOutput env;

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  private User createAndSaveUser() {
    var userOrError = userFactory.create(new User.CreateProps(name, email, password, location, null));
    var user = ((Either.Right<AppError, User>) userOrError).value();
    return env.usersRepository().save(user);
  }

  private Barber createAndSaveBarber() {
    var barberOrError = barberFactory
        .create(new Barber.CreateProps(barberName, barberLocation, description, openAtNight, openOnWeekends, userId));
    var barber = ((Either.Right<AppError, Barber>) barberOrError).value();
    return env.barbersRepository().save(barber);
  }

  @Test
  void shouldReturnUserWhenUserIdExists() {
    var savedUser = createAndSaveUser();

    var foundUser = env.sut().checkUserDoesNotExists(savedUser.getId());

    assertNotNull(foundUser);
    assertEquals(savedUser.getId(), foundUser.getId());
  }

  @Test
  void shouldThrowWhenUserIdDoesNotExist() {
    var error = assertThrows(UserRepositoryError.class, () -> {
      env.sut().checkUserDoesNotExists("non-existent-user");
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(UserRepositoryError.notFound("non-existent-user").getMessage(), error.getMessage());
  }

  @Test
  void shouldThrowWhenUserIdIsBlankOrNull() {
    var nullError = assertThrows(UserRepositoryError.class, () -> {
      env.sut().checkUserDoesNotExists(null);
    });
    var blankError = assertThrows(UserRepositoryError.class, () -> {
      env.sut().checkUserDoesNotExists("   ");
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, nullError.reason);
    assertEquals(UserRepositoryError.Reason.NOT_FOUND, blankError.reason);
  }

  @Test
  void shouldNotThrowWhenBarberDoesNotExistForUserId() {
    assertDoesNotThrow(() -> env.sut().checkBarberAlreadyExists(userId));
  }

  @Test
  void shouldThrowWhenBarberAlreadyExistsForUserId() {
    createAndSaveBarber();

    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().checkBarberAlreadyExists(userId);
    });

    assertEquals(BarberRepositoryError.Reason.ALREADY_EXISTS, error.reason);
    assertEquals(BarberRepositoryError.alreadyExistsByUserId(userId).getMessage(), error.getMessage());
  }

  @Test
  void shouldReturnBarberWhenIdExists() {
    var savedBarber = createAndSaveBarber();

    var foundBarber = env.sut().checkBarberDoesNotExists(savedBarber.getId());

    assertNotNull(foundBarber);
    assertEquals(savedBarber.getId(), foundBarber.getId());
    assertEquals(userId, foundBarber.userId);
  }

  @Test
  void shouldThrowWhenBarberIdDoesNotExist() {
    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().checkBarberDoesNotExists("non-existent-id");
    });

    assertEquals(BarberRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(BarberRepositoryError.notFound("non-existent-id").getMessage(), error.getMessage());
  }

  @Test
  void shouldThrowWhenBarberIdIsNull() {
    createAndSaveBarber();

    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().checkBarberDoesNotExists(null);
    });

    assertEquals(BarberRepositoryError.Reason.NOT_FOUND, error.reason);
  }
}
