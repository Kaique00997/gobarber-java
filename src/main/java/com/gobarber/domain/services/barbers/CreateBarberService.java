package com.gobarber.domain.services.barbers;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.BarbersUsecase;

/**
 * Creates and persists a new Barber linked to an existing User.
 */
public class CreateBarberService
    extends
      Service<CreateBarberService.Request, CreateBarberService.Response, IBarberRepository, BarbersUsecase, Barber.Factory> {

  public record Request(String name, String location, String description, boolean openAtNight, boolean openOnWeekends,
      String userId) implements ServiceRequest {}

  public record BarberOutput(String id, String name, String location, String description, Boolean openAtNight,
      Boolean openOnWeekends, String userId, Instant createdAt, Instant updatedAt) implements ServiceOutput {}

  public record Response(BarberOutput output) implements ServiceResponse<BarberOutput> {}

  public CreateBarberService(IBarberRepository barbersRepository, BarbersUsecase barbersUsecase) {
    super(barbersRepository, barbersUsecase, new Barber.Factory());
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    String normalizedUserId = request.userId() != null ? request.userId().trim() : null;

    this.usecase.checkUserDoesNotExists(normalizedUserId);
    this.usecase.checkBarberAlreadyExists(normalizedUserId);

    String normalizedLocation = request.location() != null ? request.location().trim() : null;
    String normalizedDescription = request.description() != null ? request.description().trim() : "";

    var barberOrError = this.entityFactory.create(new Barber.CreateProps(request.name(), normalizedLocation,
        normalizedDescription, request.openAtNight(), request.openOnWeekends(), normalizedUserId));

    if (barberOrError instanceof Either.Left<AppError, Barber> left) {
      return Either.left(left.value());
    }

    Barber validBarber = ((Either.Right<AppError, Barber>) barberOrError).value();

    Barber savedBarber = this.repository.save(validBarber);

    var barberOutput = new BarberOutput(savedBarber.getId(), savedBarber.name.value, savedBarber.location,
        savedBarber.description, savedBarber.openAtNight, savedBarber.openOnWeekends, savedBarber.userId,
        savedBarber.getCreatedAt(), savedBarber.getUpdatedAt());

    return Either.right(new Response(barberOutput));
  }
}
