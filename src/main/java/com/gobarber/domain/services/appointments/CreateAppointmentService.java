package com.gobarber.domain.services.appointments;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;
import com.gobarber.domain.usecases.AppointmentsUsecase;

/**
 * Creates and persists a new Appointment for a Barber and a User.
 */
public class CreateAppointmentService
    extends
      Service<CreateAppointmentService.Request, CreateAppointmentService.Response, IAppointmentRepository, AppointmentsUsecase, Appointments.Factory> {

  public record Request(String barberId, String userId, Instant solicitedDate) implements ServiceRequest {}

  public record AppointmentOutput(String id, String barberId, String userId, Instant solicitedDate,
      Instant createdAt, Instant updatedAt) implements ServiceOutput {}

  public record Response(AppointmentOutput output) implements ServiceResponse<AppointmentOutput> {}

  public CreateAppointmentService(IAppointmentRepository appointmentsRepository,
      AppointmentsUsecase appointmentsUsecase) {
    super(appointmentsRepository, appointmentsUsecase, new Appointments.Factory());
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    String normalizedBarberId = request.barberId() != null ? request.barberId().trim() : null;
    String normalizedUserId = request.userId() != null ? request.userId().trim() : null;

    this.usecase.checkBarberDoesNotExists(normalizedBarberId);
    this.usecase.checkUserDoesNotExists(normalizedUserId);

    if (request.solicitedDate() == null) {
      return Either.left(InvalidSolicitedDateError.beforeCreationDate());
    }

    this.usecase.checkAppointmentAlreadyExists(normalizedBarberId, request.solicitedDate());

    Instant now = Instant.now();

    var appointmentOrError = this.entityFactory
        .create(new Appointments.CreateProps(normalizedBarberId, normalizedUserId, request.solicitedDate(), now, now));

    if (appointmentOrError instanceof Either.Left<AppError, Appointments> left) {
      return Either.left(left.value());
    }

    Appointments validAppointment = ((Either.Right<AppError, Appointments>) appointmentOrError).value();

    Appointments savedAppointment = this.repository.save(validAppointment);

    var appointmentOutput = new AppointmentOutput(savedAppointment.getId(), savedAppointment.barberId,
        savedAppointment.userId, savedAppointment.solicitedDate, savedAppointment.getCreatedAt(),
        savedAppointment.getUpdatedAt());

    return Either.right(new Response(appointmentOutput));
  }
}
