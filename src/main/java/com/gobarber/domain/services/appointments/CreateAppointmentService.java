package com.gobarber.domain.services.appointments;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.domain.usecases.BarbersUsecase;
import com.gobarber.domain.usecases.UsersUsecase;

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

  private final BarbersUsecase barbersUsecase;
  private final UsersUsecase usersUsecase;

  public CreateAppointmentService(IAppointmentRepository appointmentsRepository,
      AppointmentsUsecase appointmentsUsecase, BarbersUsecase barbersUsecase, UsersUsecase usersUsecase) {
    super(appointmentsRepository, appointmentsUsecase, new Appointments.Factory());

    this.barbersUsecase = barbersUsecase;
    this.usersUsecase = usersUsecase;
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    if (request.barberId() == null || request.barberId().isBlank()) {
      throw BarberRepositoryError.notFound(request.barberId());
    }

    if (request.userId() == null || request.userId().isBlank()) {
      throw UserRepositoryError.notFound(request.userId());
    }

    if (request.solicitedDate() == null) {
      return Either.left(InvalidSolicitedDateError.beforeCreationDate());
    }

    String normalizedBarberId = request.barberId().trim();
    String normalizedUserId = request.userId().trim();

    this.barbersUsecase.checkBarberDoesNotExists(normalizedBarberId);
    this.usersUsecase.checkUserDoesNotExists(normalizedUserId);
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
