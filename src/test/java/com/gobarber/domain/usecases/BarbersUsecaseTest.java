package com.gobarber.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.shared.BaseTest;

class BarbersUsecaseTest extends BaseTest<BarbersUsecase> {
  private record SutOutput(BarbersUsecase sut, InMemoryBarberRepository barbersRepository) {}

  private final Barber.Factory barberFactory = new Barber.Factory();
  private final String description = "Experienced barber";
  private final String userId = "user-123-456";

  private SutOutput makeSut() {
    var barbersRepository = new InMemoryBarberRepository();
    this.sut = new BarbersUsecase(barbersRepository);

    return new SutOutput(this.sut, barbersRepository);
  }

  private SutOutput env;

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  private Barber createAndSaveBarber() {
    var barberOrError = barberFactory
        .create(new Barber.CreateProps(name, location, description, true, true, userId));
    var barber = ((Either.Right<AppError, Barber>) barberOrError).value();
    return env.barbersRepository().save(barber);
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
