package com.gobarber.domain.services.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class CreateAppointmentServiceTest extends BaseTest<CreateAppointmentService> {
  private record SutOutput(CreateAppointmentService sut, InMemoryAppointmentRepository appointmentsRepository,
      InMemoryBarberRepository barbersRepository, InMemoryUserRepository usersRepository) {}

  private final Barber.Factory barberFactory = new Barber.Factory();
  private final User.Factory userFactory = new User.Factory();

  private SutOutput makeSut() {
    var appointmentsRepository = new InMemoryAppointmentRepository();
    var barbersRepository = new InMemoryBarberRepository();
    var usersRepository = new InMemoryUserRepository();
    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository, barbersRepository, usersRepository);

    this.sut = new CreateAppointmentService(appointmentsRepository, appointmentsUsecase);

    return new SutOutput(this.sut, appointmentsRepository, barbersRepository, usersRepository);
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

  private Barber registerBarber(String ownerUserId) {
    var barberOrError = barberFactory.create(
        new Barber.CreateProps(barberName, barberLocation, description, openAtNight, openOnWeekends, ownerUserId));
    var barber = ((Either.Right<AppError, Barber>) barberOrError).value();
    return env.barbersRepository().save(barber);
  }

  @Test
  void shouldBeAbleToCreateANewAppointment() {
    var user = registerUser();
    var barber = registerBarber(user.getId());
    Instant futureSolicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);

    var response = env.sut()
        .handle(new CreateAppointmentService.Request(barber.getId(), user.getId(), futureSolicitedDate));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, CreateAppointmentService.Response>) response).value();

    assertNotNull(data);
    assertNotNull(data.output().id());
    assertEquals(barber.getId(), data.output().barberId());
    assertEquals(user.getId(), data.output().userId());
    assertEquals(futureSolicitedDate, data.output().solicitedDate());
    assertEquals(1, env.appointmentsRepository().items.size());
  }

  @Test
  void shouldNotCreateAppointmentWhenBarberDoesNotExist() {
    var user = registerUser();
    Instant futureSolicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);

    var error = assertThrows(BarberRepositoryError.class, () -> {
      env.sut().handle(new CreateAppointmentService.Request("invalid-barber", user.getId(), futureSolicitedDate));
    });

    assertEquals(BarberRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(BarberRepositoryError.notFound("invalid-barber").getMessage(), error.getMessage());
    assertTrue(env.appointmentsRepository().items.isEmpty());
  }

  @Test
  void shouldNotCreateAppointmentWhenUserDoesNotExist() {
    var owner = registerUser();
    var barber = registerBarber(owner.getId());
    Instant futureSolicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);

    var error = assertThrows(UserRepositoryError.class, () -> {
      env.sut().handle(new CreateAppointmentService.Request(barber.getId(), "invalid-user", futureSolicitedDate));
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(UserRepositoryError.notFound("invalid-user").getMessage(), error.getMessage());
    assertTrue(env.appointmentsRepository().items.isEmpty());
  }

  @Test
  void shouldNotCreateAppointmentWhenBarberIsAlreadyBookedAtDate() {
    var user = registerUser();
    var barber = registerBarber(user.getId());
    Instant futureSolicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);
    var request = new CreateAppointmentService.Request(barber.getId(), user.getId(), futureSolicitedDate);

    env.sut().handle(request);

    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut().handle(request);
    });

    assertEquals(AppointmentRepositoryError.Reason.ALREADY_BOOKED, error.reason);
    assertEquals(
        AppointmentRepositoryError.barberAlreadyBooked(barber.getId(), futureSolicitedDate.toString()).getMessage(),
        error.getMessage());
  }

  @Test
  void shouldReturnLeftWhenSolicitedDateIsInThePast() {
    var user = registerUser();
    var barber = registerBarber(user.getId());

    var response = env.sut()
        .handle(new CreateAppointmentService.Request(barber.getId(), user.getId(), invalidSolicitedDate));

    assertTrue(response.isLeft());
    assertTrue(env.appointmentsRepository().items.isEmpty());

    if (response instanceof Either.Left<AppError, CreateAppointmentService.Response> left) {
      assertInstanceOf(InvalidSolicitedDateError.class, left.value());
      assertEquals(InvalidSolicitedDateError.Reason.BEFORE_CREATION_DATE, left.value().reason);
    }
  }

  @Test
  void shouldReturnLeftWhenSolicitedDateIsNull() {
    var user = registerUser();
    var barber = registerBarber(user.getId());

    var response = env.sut().handle(new CreateAppointmentService.Request(barber.getId(), user.getId(), null));

    assertTrue(response.isLeft());
    assertTrue(env.appointmentsRepository().items.isEmpty());

    if (response instanceof Either.Left<AppError, CreateAppointmentService.Response> left) {
      assertInstanceOf(InvalidSolicitedDateError.class, left.value());
    }
  }
}
