
package com.gobarber.domain.services.appointments;

import java.util.ArrayDeque;
import java.util.Deque;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.AppointmentsUsecase;

public class GetUserAppointmentsService
    extends
      Service<GetUserAppointmentsService.Request, GetUserAppointmentsService.Response, IAppointmentRepository, AppointmentsUsecase, Appointments.Factory> {

  public record Request(String userId) implements ServiceRequest {}

  public record AppointmentStackOutput(Deque<Appointments> appointments) implements ServiceOutput {}

  public record Response(AppointmentStackOutput output) implements ServiceResponse<AppointmentStackOutput> {}

  public GetUserAppointmentsService(IAppointmentRepository repository, AppointmentsUsecase usecase) {
    super(repository, usecase, null);
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    Deque<Appointments> appointments = new ArrayDeque<>(repository.findAllByUserId(request.userId()));

    return Either.right(new Response(new AppointmentStackOutput(appointments)));
  }
}
