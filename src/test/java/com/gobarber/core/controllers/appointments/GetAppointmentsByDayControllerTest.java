
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.services.appointments.GetAppointmentsByDayService;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class GetAppointmentsByDayControllerTest extends BaseTest<GetAppointmentsByDayController> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private Appointments.Factory appointmentFactory;
  private final LocalDate requestedDay = LocalDate.of(2024, 6, 3);

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    appointmentFactory = new Appointments.Factory();

    sut = AppointmentsFactory.make(appointmentsRepository, new InMemoryBarberRepository(), new InMemoryUserRepository())
        .getAppointmentsByDayController();
  }

  private Appointments createAppointment(String appointmentUserId, Instant date) {
    var result = appointmentFactory
        .create(new Appointments.CreateProps(barberId, appointmentUserId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  private HttpRequest validRequest(LocalDate day) {
    return new HttpRequest(Map.of("day", day.toString()));
  }

  @Test
  void shouldReturn200AndAppointmentsFromRequestedDay() {
    var first = createAppointment(userId, Instant.parse("2024-06-03T12:00:00Z"));
    var second = createAppointment(userId, Instant.parse("2024-06-04T02:00:00Z"));
    createAppointment(userId, Instant.parse("2024-06-04T03:00:00Z"));

    var response = sut.execute(validRequest(requestedDay));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetAppointmentsByDayService.Response.class, response.body());

    var data = (GetAppointmentsByDayService.Response) response.body();
    var appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(LinkedList.class, appointments);
  }

  @Test
  void shouldReturn200AndEmptyListWhenThereAreNoAppointmentsOnRequestedDay() {
    var response = sut.execute(validRequest(requestedDay));

    assertEquals(200, response.statusCode());
    assertInstanceOf(GetAppointmentsByDayService.Response.class, response.body());

    var data = (GetAppointmentsByDayService.Response) response.body();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(LinkedList.class, data.output().appointments());
  }

  @Test
  void shouldReturn500WhenDayHasInvalidFormat() {
    var response = sut.execute(new HttpRequest(Map.of("day", "invalid-date")));

    assertEquals(500, response.statusCode());
  }
}
