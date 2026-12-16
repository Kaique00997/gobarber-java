package com.gobarber.domain.services.users;

import java.time.Instant;

import com.gobarber.domain.bases.Service;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.domain.entities.User;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidCredentialsError;
import com.gobarber.domain.usecases.UsersUsecase;
import com.gobarber.core.adapters.models.IHashAdapter;
import com.gobarber.core.adapters.models.ITokenAdapter;
/**
 * Authenticates a user with email and password and returns a JWT token.
 */
public class AuthenticateUserService
    extends
      Service<AuthenticateUserService.Request, AuthenticateUserService.Response, IUserRepository, UsersUsecase, User.Factory> {

  public record Request(String email, String password) implements ServiceRequest {}

  public record UserOutput(String id, String name, String email, String location, String avatar, Instant createdAt,
      Instant updatedAt) implements ServiceOutput {}

  public record Response(UserOutput output, String token) implements ServiceResponse<UserOutput> {}

  private final IHashAdapter hashAdapter;
  private final ITokenAdapter tokenAdapter;

  public AuthenticateUserService(IUserRepository usersRepository, IHashAdapter hashAdapter,
      ITokenAdapter tokenAdapter) {
    super(usersRepository, null, null);

    this.hashAdapter = hashAdapter;
    this.tokenAdapter = tokenAdapter;
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    if (request == null || request.email() == null || request.password() == null) {
      return Either.left(InvalidCredentialsError.invalidCredentials());
    }

    var userOptional = this.repository.findByEmail(request.email());

    if (userOptional.isEmpty()) {
      return Either.left(InvalidCredentialsError.invalidCredentials());
    }

    User user = userOptional.get();
    boolean passwordMatches = this.hashAdapter.compareHash(request.password(), user.password);

    if (!passwordMatches) {
      return Either.left(InvalidCredentialsError.invalidCredentials());
    }
    String token = this.tokenAdapter.createToken(user.getId());

    var userOutput = new UserOutput(user.getId(), user.name.value, user.email, user.location, user.avatar,
        user.getCreatedAt(), user.getUpdatedAt());

    return Either.right(new Response(userOutput, token));
  }
}
