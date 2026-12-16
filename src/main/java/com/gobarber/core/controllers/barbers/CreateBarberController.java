
package com.gobarber.core.controllers.barbers;

import java.util.Map;

import com.gobarber.core.bases.Controller;
import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.domain.shared.AppError;

public class CreateBarberController extends Controller<CreateBarberService> {

  public CreateBarberController(CreateBarberService createBarberService) {
    super(createBarberService);
  }

  @Override
  public HttpResponse execute(HttpRequest request) {
    try {
      Map<String, String> body = request.body();

      var serviceRequest = new CreateBarberService.Request(body.get("name"), body.get("location"),
          body.get("description"), Boolean.parseBoolean(body.get("openAtNight")),
          Boolean.parseBoolean(body.get("openOnWeekends")), body.get("userId"));

      var result = this.service.handle(serviceRequest);

      return this.evaluate(result, 201);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
