
package com.gobarber.core.controllers.appointments;

import java.time.Instant;
import java.util.Map;

import com.gobarber.core.bases.Controller;
import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.domain.services.appointments.CreateAppointmentService;
import com.gobarber.domain.shared.AppError;

public class CreateAppointmentController extends Controller<CreateAppointmentService> {

  public CreateAppointmentController(CreateAppointmentService createAppointmentService) {
    super(createAppointmentService);
  }

  @Override
  public HttpResponse execute(HttpRequest request) {
    try {
      Map<String, String> body = request.body();

      var serviceRequest = new CreateAppointmentService.Request(body.get("barberId"), body.get("userId"),
          Instant.parse(body.get("solicitedDate")));

      var result = this.service.handle(serviceRequest);

      return this.evaluate(result, 201);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
