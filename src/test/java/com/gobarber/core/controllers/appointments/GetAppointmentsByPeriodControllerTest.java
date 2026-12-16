
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.services.appointments.GetAppointmentsByPeriodService;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class GetAppointmentsByPeriodControllerTest extends BaseTest<GetAppointmentsByPeriodController> {

  private InMemoryAppointmentRepository appointmentsRepository;
  private Appointments.Factory appointmentFactory;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    appointmentFactory = new Appointments.Factory();

    sut = AppointmentsFactory.make(appointmentsRepository, new InMemoryBarberRepository(), new InMemoryUserRepository())
        .getAppointmentsByPeriodController();
  }

  private Appointments createAppointment(Instant date) {
    var result = appointmentFactory.create(new Appointments.CreateProps(barberId, userId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  private HttpRequest validRequest(Instant start, Instant end) {
    return new HttpRequest(Map.of("start", start.toString(), "end", end.toString()));
  }

  @Test
  void shouldReturn200AndAppointmentsWithinRequestedPeriod() {
    var start = Instant.parse("2024-06-03T00:00:00Z");
    var end = Instant.parse("2024-06-10T00:00:00Z");

    var first = createAppointment(Instant.parse("2024-06-03T00:00:00Z"));
    var second = createAppointment(Instant.parse("2024-06-05T12:00:00Z"));
    createAppointment(Instant.parse("2024-06-10T00:00:00Z"));

    var response = sut.execute(validRequest(start, end));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetAppointmentsByPeriodService.Response.class, response.body());

    var data = (GetAppointmentsByPeriodService.Response) response.body();
    Queue<Appointments> appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(LinkedList.class, appointments);
  }

  @Test
  void shouldReturn200AndEmptyQueueWhenThereAreNoAppointmentsInPeriod() {
    var start = Instant.parse("2024-06-03T00:00:00Z");
    var end = Instant.parse("2024-06-10T00:00:00Z");

    var response = sut.execute(validRequest(start, end));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetAppointmentsByPeriodService.Response.class, response.body());

    var data = (GetAppointmentsByPeriodService.Response) response.body();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(LinkedList.class, data.output().appointments());
  }

  @Test
  void shouldReturn500WhenPeriodHasInvalidDateFormat() {
    var response = new HttpRequest(Map.of("start", "invalid-date", "end", "2024-06-10T00:00:00Z"));

    var result = sut.execute(response);

    assertEquals(500, result.statusCode());
  }
}
