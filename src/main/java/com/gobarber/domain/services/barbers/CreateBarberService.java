package com.gobarber.domain.services.barbers;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.UserRepositoryError;
import com.gobarber.domain.usecases.BarbersUsecase;
import com.gobarber.domain.usecases.UsersUsecase;

/**
 * Creates and persists a new Barber linked to an existing User.
 */
public class CreateBarberService
    extends
      Service<CreateBarberService.Request, CreateBarberService.Response, IBarberRepository, BarbersUsecase, Barber.Factory> {

  public record Request(String name, String location, String description, boolean openAtNight,
      boolean openOnWeekends, String userId) implements ServiceRequest {}

  public record BarberOutput(String id, String name, String location, String description, Boolean openAtNight,
      Boolean openOnWeekends, String userId, Instant createdAt, Instant updatedAt) implements ServiceOutput {}

  public record Response(BarberOutput output) implements ServiceResponse<BarberOutput> {}

  private final UsersUsecase usersUsecase;

  public CreateBarberService(IBarberRepository barbersRepository, BarbersUsecase barbersUsecase,
      UsersUsecase usersUsecase) {
    super(barbersRepository, barbersUsecase, new Barber.Factory());

    this.usersUsecase = usersUsecase;
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    if (request.userId() == null || request.userId().isBlank()) {
      throw UserRepositoryError.notFound(request.userId());
    }

    this.usersUsecase.checkUserDoesNotExists(request.userId());
    this.usecase.checkBarberAlreadyExists(request.userId());

    String normalizedLocation = request.location() != null ? request.location().trim() : null;
    String normalizedDescription = request.description() != null ? request.description().trim() : "";

    var barberOrError = this.entityFactory.create(new Barber.CreateProps(request.name(), normalizedLocation,
        normalizedDescription, request.openAtNight(), request.openOnWeekends(), request.userId()));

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
