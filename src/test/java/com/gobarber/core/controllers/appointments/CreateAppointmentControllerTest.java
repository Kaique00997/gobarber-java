
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.core.factories.BarberFactory;
import com.gobarber.core.factories.UserFactory;
import com.gobarber.domain.services.appointments.CreateAppointmentService;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.domain.services.users.CreateUserService;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class CreateAppointmentControllerTest extends BaseTest<CreateAppointmentController> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private InMemoryBarberRepository barbersRepository;
  private InMemoryUserRepository usersRepository;
  private String registeredUserId;
  private String registeredBarberId;
  private Instant futureDate;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    barbersRepository = new InMemoryBarberRepository();
    usersRepository = new InMemoryUserRepository();

    var userModule = UserFactory.make(usersRepository);
    var userResult = userModule.createUserService()
        .handle(new CreateUserService.Request(name, email, password, location));

    registeredUserId = ((Either.Right<AppError, CreateUserService.Response>) userResult).value().output().id();

    var barberModule = BarberFactory.make(barbersRepository, usersRepository);
    var barberResult = barberModule.createBarberService().handle(new CreateBarberService.Request(barberName,
        barberLocation, description, openAtNight, openOnWeekends, registeredUserId));

    registeredBarberId = ((Either.Right<AppError, CreateBarberService.Response>) barberResult).value().output().id();

    sut = AppointmentsFactory.make(appointmentsRepository, barbersRepository, usersRepository)
        .createAppointmentController();

    futureDate = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
  }

  private HttpRequest validRequest(String barberId, String userId, Instant date) {
    return new HttpRequest(Map.of("barberId", barberId, "userId", userId, "solicitedDate", date.toString()));
  }

  @Test
  void shouldReturn201AndAppointmentResponseWhenRequestIsValid() {
    var response = sut.execute(validRequest(registeredBarberId, registeredUserId, futureDate));

    assertEquals(201, response.statusCode());
    assertInstanceOf(CreateAppointmentService.Response.class, response.body());

    var data = (CreateAppointmentService.Response) response.body();

    assertNotNull(data.output().id());
    assertEquals(registeredBarberId, data.output().barberId());
    assertEquals(registeredUserId, data.output().userId());
    assertEquals(futureDate, data.output().solicitedDate());
    assertEquals(1, appointmentsRepository.items.size());
  }

  @Test
  void shouldReturn404WhenBarberDoesNotExist() {
    var response = sut.execute(validRequest("invalid-barber-id", registeredUserId, futureDate));

    assertEquals(404, response.statusCode());
  }

  @Test
  void shouldReturn404WhenUserDoesNotExist() {
    var response = sut.execute(validRequest(registeredBarberId, "invalid-user-id", futureDate));

    assertEquals(404, response.statusCode());
  }

  @Test
  void shouldReturn406WhenBarberIsAlreadyBooked() {
    sut.execute(validRequest(registeredBarberId, registeredUserId, futureDate));

    var response = sut.execute(validRequest(registeredBarberId, registeredUserId, futureDate));

    assertEquals(406, response.statusCode());
    assertEquals(1, appointmentsRepository.items.size());
  }
}
