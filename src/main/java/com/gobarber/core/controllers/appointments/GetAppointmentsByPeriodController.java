
package com.gobarber.core.controllers.appointments;

import java.time.Instant;
import java.util.Map;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.core.bases.Controller;
import com.gobarber.domain.services.appointments.GetAppointmentsByPeriodService;
import com.gobarber.domain.shared.AppError;

public class GetAppointmentsByPeriodController extends Controller<GetAppointmentsByPeriodService> {

  public GetAppointmentsByPeriodController(GetAppointmentsByPeriodService service) {
    super(service);
  }

  @Override
  public HttpResponse execute(HttpRequest request) {
    try {
      Map<String, String> body = request.body();

      var serviceRequest = new GetAppointmentsByPeriodService.Request(Instant.parse(body.get("start")),
          Instant.parse(body.get("end")));

      var result = this.service.handle(serviceRequest);

      return this.evaluate(result, 200);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
