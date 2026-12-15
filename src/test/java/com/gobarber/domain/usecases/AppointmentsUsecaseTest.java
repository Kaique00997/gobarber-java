package com.gobarber.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.shared.BaseTest;

class AppointmentsUsecaseTest extends BaseTest<AppointmentsUsecase> {
  private record SutOutput(AppointmentsUsecase sut, InMemoryAppointmentRepository appointmentsRepository) {}

  private final Appointments.Factory appointmentsFactory = new Appointments.Factory();
  private final String barberId = "barber-123-456";
  private final String userId = "user-123-456";
  private final Instant solicitedDate = Instant.now().plus(2, ChronoUnit.DAYS);

  private SutOutput makeSut() {
    var appointmentsRepository = new InMemoryAppointmentRepository();
    this.sut = new AppointmentsUsecase(appointmentsRepository);

    return new SutOutput(this.sut, appointmentsRepository);
  }

  private SutOutput env;

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  private Appointments createAndSaveAppointment() {
    Instant now = Instant.now();
    var appointmentOrError = appointmentsFactory
        .create(new Appointments.CreateProps(barberId, userId, solicitedDate, now, now));
    var appointment = ((Either.Right<AppError, Appointments>) appointmentOrError).value();
    return env.appointmentsRepository().save(appointment);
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
