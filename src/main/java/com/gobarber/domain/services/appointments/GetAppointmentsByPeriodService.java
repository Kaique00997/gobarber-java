
package com.gobarber.domain.services.appointments;

import java.time.Instant;
import java.util.LinkedList;
import java.util.Queue;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.AppointmentsUsecase;

public class GetAppointmentsByPeriodService
    extends
      Service<GetAppointmentsByPeriodService.Request, GetAppointmentsByPeriodService.Response, IAppointmentRepository, AppointmentsUsecase, Appointments.Factory> {

  public record Request(Instant start, Instant end) implements ServiceRequest {}

  public record AppointmentQueueOutput(Queue<Appointments> appointments) implements ServiceOutput {}

  public record Response(AppointmentQueueOutput output) implements ServiceResponse<AppointmentQueueOutput> {}

  public GetAppointmentsByPeriodService(IAppointmentRepository repository, AppointmentsUsecase usecase) {
    super(repository, usecase, null);
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    Queue<Appointments> appointments = new LinkedList<>(
        repository.findAllBySolicitedDateBetween(request.start(), request.end()));

    return Either.right(new Response(new AppointmentQueueOutput(appointments)));
  }
}
