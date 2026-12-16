package com.gobarber.core.factories;

import com.gobarber.core.controllers.users.CreateUserController;
import com.gobarber.core.controllers.users.AuthenticateUserController;

import com.gobarber.domain.services.users.CreateUserService;
import com.gobarber.domain.services.users.AuthenticateUserService;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.core.adapters.implementations.HashAdapter;
import com.gobarber.core.adapters.implementations.TokenAdapter;

import com.gobarber.domain.usecases.UsersUsecase;

public final class UserFactory {
  private UserFactory() {}

  public record UserModule(CreateUserService createUserService, CreateUserController createUserController,
      AuthenticateUserService authenticateUserService, AuthenticateUserController authenticateUserController) {

  }

  public static UserModule make(IUserRepository userRepository) {
    var usersUsecase = new UsersUsecase(userRepository);
    var hashAdapter = new HashAdapter();
    var tokenAdapter = new TokenAdapter();

    var createUserService = new CreateUserService(userRepository, usersUsecase, hashAdapter, tokenAdapter);
    var createUserController = new CreateUserController(createUserService);
    var authenticateUserService = new AuthenticateUserService(userRepository, hashAdapter, tokenAdapter);
    var authenticateUserController = new AuthenticateUserController(authenticateUserService);

    // return new UserModule(createUserService, createUserController,
    // authenticateUserController, authenticateUserService);

    return new UserModule(createUserService, createUserController, authenticateUserService, authenticateUserController);
  }
}
