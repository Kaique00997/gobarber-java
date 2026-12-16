
package com.gobarber.domain.services.appointments;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedList;
import java.util.List;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.AppointmentsUsecase;

public class GetAppointmentsByDayService
    extends
      Service<GetAppointmentsByDayService.Request, GetAppointmentsByDayService.Response, IAppointmentRepository, AppointmentsUsecase, Appointments.Factory> {

  private static final ZoneOffset TIME_ZONE = ZoneOffset.ofHours(-3);

  public record Request(LocalDate day) implements ServiceRequest {}

  public record AppointmentListOutput(List<Appointments> appointments) implements ServiceOutput {}

  public record Response(AppointmentListOutput output) implements ServiceResponse<AppointmentListOutput> {}

  public GetAppointmentsByDayService(IAppointmentRepository repository, AppointmentsUsecase usecase) {
    super(repository, usecase, null);
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    LocalDate day = request.day();

    var start = day.atStartOfDay(TIME_ZONE).toInstant();
    var end = day.plusDays(1).atStartOfDay(TIME_ZONE).toInstant();

    List<Appointments> appointments = new LinkedList<>(repository.findAllBySolicitedDateBetween(start, end));

    return Either.right(new Response(new AppointmentListOutput(appointments)));
  }
}
