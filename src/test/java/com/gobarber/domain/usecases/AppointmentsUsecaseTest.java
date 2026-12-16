package com.gobarber.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class AppointmentsUsecaseTest extends BaseTest<AppointmentsUsecase> {
  private record SutOutput(AppointmentsUsecase sut, InMemoryAppointmentRepository appointmentsRepository,
      InMemoryBarberRepository barbersRepository, InMemoryUserRepository usersRepository) {}

  private final Appointments.Factory appointmentsFactory = new Appointments.Factory();
  private final Barber.Factory barberFactory = new Barber.Factory();
  private final User.Factory userFactory = new User.Factory();

  private SutOutput makeSut() {
    var appointmentsRepository = new InMemoryAppointmentRepository();
    var barbersRepository = new InMemoryBarberRepository();
    var usersRepository = new InMemoryUserRepository();
    this.sut = new AppointmentsUsecase(appointmentsRepository, barbersRepository, usersRepository);

    return new SutOutput(this.sut, appointmentsRepository, barbersRepository, usersRepository);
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

  private Appointments createAndSaveAppointment() {
    var appointmentOrError = appointmentsFactory
        .create(new Appointments.CreateProps(barberId, userId, solicitedDate, createdAt, updatedAt));
    var appointment = ((Either.Right<AppError, Appointments>) appointmentOrError).value();
    return env.appointmentsRepository().save(appointment);
  }

  @Test
  void shouldReturnBarberWhenBarberIdExists() {
    var savedBarber = createAndSaveBarber();

    var foundBarber = env.sut().checkBarberDoesNotExists(savedBarber.getId());

    assertNotNull(foundBarber);
    assertEquals(savedBarber.getId(), foundBarber.getId());
  }

  @Test
  void shouldThrowWhenBarberIdDoesNotExist() {
    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().checkBarberDoesNotExists("non-existent-barber");
    });

    assertEquals(BarberRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(BarberRepositoryError.notFound("non-existent-barber").getMessage(), error.getMessage());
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
  void shouldNotThrowWhenBarberSlotIsAvailable() {
    assertDoesNotThrow(() -> env.sut().checkAppointmentAlreadyExists(barberId, solicitedDate));
  }

  @Test
  void shouldThrowWhenBarberAlreadyHasAppointmentAtDate() {
    createAndSaveAppointment();

    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut().checkAppointmentAlreadyExists(barberId, solicitedDate);
    });

    assertEquals(AppointmentRepositoryError.Reason.ALREADY_BOOKED, error.reason);
    assertEquals(AppointmentRepositoryError.barberAlreadyBooked(barberId, solicitedDate.toString()).getMessage(),
        error.getMessage());
  }

  @Test
  void shouldReturnAppointmentWhenIdExists() {
    var savedAppointment = createAndSaveAppointment();

    var foundAppointment = env.sut().checkAppointmentDoesNotExists(savedAppointment.getId());

    assertNotNull(foundAppointment);
    assertEquals(savedAppointment.getId(), foundAppointment.getId());
    assertEquals(barberId, foundAppointment.barberId);
  }

  @Test
  void shouldThrowWhenAppointmentIdDoesNotExist() {
    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut().checkAppointmentDoesNotExists("non-existent-id");
    });

    assertEquals(AppointmentRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(AppointmentRepositoryError.notFound("non-existent-id").getMessage(), error.getMessage());
  }

  @Test
  void shouldThrowWhenAppointmentIdIsNull() {
    createAndSaveAppointment();

    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut().checkAppointmentDoesNotExists(null);
    });

    assertEquals(AppointmentRepositoryError.Reason.NOT_FOUND, error.reason);
  }
}
