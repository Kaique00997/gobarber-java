
package com.gobarber.domain.services.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayDeque;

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

class GetUserAppointmentsServiceTest extends BaseTest<GetUserAppointmentsService> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private final Appointments.Factory appointmentFactory = new Appointments.Factory();

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository, new InMemoryBarberRepository(),
        new InMemoryUserRepository());
    sut = new GetUserAppointmentsService(appointmentsRepository, appointmentsUsecase);
  }

  private Appointments createAppointment(String appointmentUserId, Instant date) {
    var result = appointmentFactory
        .create(new Appointments.CreateProps(barberId, appointmentUserId, date, createdAt, updatedAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    return appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnOnlyAppointmentsFromRequestedUser() {
    var first = createAppointment(userId, solicitedDate);
    var second = createAppointment(userId, newSolicitedDate);
    createAppointment("another-user", solicitedDate);

    var response = sut.handle(new GetUserAppointmentsService.Request(userId));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetUserAppointmentsService.Response>) response).value();
    var appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.contains(first));
    assertTrue(appointments.contains(second));
    assertInstanceOf(ArrayDeque.class, appointments);
  }

  @Test
  void shouldReturnEmptyStackWhenUserHasNoAppointments() {
    var response = sut.handle(new GetUserAppointmentsService.Request(userId));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, GetUserAppointmentsService.Response>) response).value();

    assertTrue(data.output().appointments().isEmpty());
    assertInstanceOf(ArrayDeque.class, data.output().appointments());
  }
}
