
package com.gobarber.domain.services.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.LinkedList;
import java.util.Queue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class GetAppointmentsByPeriodServiceTest extends BaseTest<GetAppointmentsByPeriodService> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private final Appointments.Factory appointmentFactory = new Appointments.Factory();

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository, new InMemoryBarberRepository(),
        new InMemoryUserRepository());
    sut = new GetAppointmentsByPeriodService(appointmentsRepository, appointmentsUsecase);
  }

  private Appointments createAppointment(Instant date) {
    var result = appointmentFactory.create(new Appointments.CreateProps(barberId, userId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnAppointmentsWithinRequestedPeriod() {
    var start = Instant.parse("2024-06-03T00:00:00Z");
    var end = Instant.parse("2024-06-10T00:00:00Z");

    var first = createAppointment(Instant.parse("2024-06-03T00:00:00Z"));
    var second = createAppointment(Instant.parse("2024-06-05T12:00:00Z"));
    createAppointment(Instant.parse("2024-06-10T00:00:00Z"));

    var response = sut.handle(new GetAppointmentsByPeriodService.Request(start, end));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetAppointmentsByPeriodService.Response>) response).value();
    Queue<Appointments> appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(LinkedList.class, appointments);
  }

  @Test
  void shouldReturnEmptyQueueWhenThereAreNoAppointmentsInPeriod() {
    var response = sut.handle(new GetAppointmentsByPeriodService.Request(Instant.parse("2024-06-03T00:00:00Z"),
        Instant.parse("2024-06-10T00:00:00Z")));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetAppointmentsByPeriodService.Response>) response).value();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(LinkedList.class, data.output().appointments());
  }
}
