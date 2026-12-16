
package com.gobarber.domain.services.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedList;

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

class GetAppointmentsByDayServiceTest extends BaseTest<GetAppointmentsByDayService> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private final Appointments.Factory appointmentFactory = new Appointments.Factory();

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository, new InMemoryBarberRepository(),
        new InMemoryUserRepository());
    sut = new GetAppointmentsByDayService(appointmentsRepository, appointmentsUsecase);
  }

  private Appointments createAppointment(String userId, Instant date) {
    var result = appointmentFactory.create(new Appointments.CreateProps(barberId, userId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnAppointmentsFromRequestedDay() {
    var day = LocalDate.of(2024, 6, 3);

    var first = createAppointment(userId, Instant.parse("2024-06-03T12:00:00Z"));
    var second = createAppointment(userId, Instant.parse("2024-06-04T02:00:00Z"));
    createAppointment(userId, Instant.parse("2024-06-04T03:00:00Z"));

    var response = sut.handle(new GetAppointmentsByDayService.Request(day));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetAppointmentsByDayService.Response>) response).value();
    var appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(LinkedList.class, appointments);
  }

  @Test
  void shouldReturnEmptyListWhenThereAreNoAppointmentsOnRequestedDay() {
    var response = sut.handle(new GetAppointmentsByDayService.Request(LocalDate.of(2024, 6, 3)));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetAppointmentsByDayService.Response>) response).value();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(LinkedList.class, data.output().appointments());
  }
}
