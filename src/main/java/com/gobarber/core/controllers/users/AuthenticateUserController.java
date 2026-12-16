package com.gobarber.core.controllers.users;

import java.util.Map;

import com.gobarber.core.bases.Controller;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;

import com.gobarber.domain.services.users.AuthenticateUserService;

import com.gobarber.domain.shared.AppError;

public class AuthenticateUserController extends Controller<AuthenticateUserService> {
  public AuthenticateUserController(AuthenticateUserService authenticateUserService) {
    super(authenticateUserService);
  }

  @Override
  public HttpResponse execute(HttpRequest request) {
    try {
      Map<String, String> body = request.body();

      var serviceRequest = new AuthenticateUserService.Request(body.get("email"), body.get("password"));

      var result = this.service.handle(serviceRequest);

      return this.evaluate(result, 200);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
