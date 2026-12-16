
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.services.appointments.GetUserAppointmentsService;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class GetUserAppointmentsControllerTest extends BaseTest<GetUserAppointmentsController> {

  private InMemoryAppointmentRepository appointmentsRepository;
  private Appointments.Factory appointmentFactory;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    appointmentFactory = new Appointments.Factory();

    sut = AppointmentsFactory.make(appointmentsRepository, new InMemoryBarberRepository(), new InMemoryUserRepository())
        .getUserAppointmentsController();
  }

  private Appointments createAppointment(String appointmentUserId, Instant date) {
    var result = appointmentFactory
        .create(new Appointments.CreateProps(barberId, appointmentUserId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  private HttpRequest validRequest(String requestedUserId) {
    return new HttpRequest(Map.of("userId", requestedUserId));
  }

  @Test
  void shouldReturn200AndOnlyAppointmentsFromRequestedUser() {
    var first = createAppointment(userId, solicitedDate);
    var second = createAppointment(userId, newSolicitedDate);
    createAppointment("another-user", solicitedDate);

    var response = sut.execute(validRequest(userId));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetUserAppointmentsService.Response.class, response.body());

    var data = (GetUserAppointmentsService.Response) response.body();
    var appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(ArrayDeque.class, appointments);
  }

  @Test
  void shouldReturn200AndEmptyStackWhenUserHasNoAppointments() {
    var response = sut.execute(validRequest(userId));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetUserAppointmentsService.Response.class, response.body());

    var data = (GetUserAppointmentsService.Response) response.body();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(ArrayDeque.class, data.output().appointments());
  }

  @Test
  void shouldReturn400WhenUserIdIsMissing() {
    var response = sut.execute(new HttpRequest(Map.of()));

    assertEquals(400, response.statusCode());
  }
}
