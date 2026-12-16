
package com.gobarber.core.factories;

import com.gobarber.core.controllers.appointments.CreateAppointmentController;
import com.gobarber.core.controllers.appointments.GetAppointmentsByDayController;
import com.gobarber.core.controllers.appointments.GetAppointmentsByPeriodController;
import com.gobarber.core.controllers.appointments.GetUserAppointmentsController;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.services.appointments.CreateAppointmentService;
import com.gobarber.domain.services.appointments.GetAppointmentsByDayService;
import com.gobarber.domain.services.appointments.GetAppointmentsByPeriodService;
import com.gobarber.domain.services.appointments.GetUserAppointmentsService;
import com.gobarber.domain.usecases.AppointmentsUsecase;

public final class AppointmentsFactory {
  private AppointmentsFactory() {}

  public record AppointmentsModule(CreateAppointmentService createAppointmentService,
      GetAppointmentsByDayService getAppointmentsByDayService,
      GetAppointmentsByPeriodService getAppointmentsByPeriodService,
      GetUserAppointmentsService getUserAppointmentsService, CreateAppointmentController createAppointmentController,
      GetAppointmentsByDayController getAppointmentsByDayController,
      GetAppointmentsByPeriodController getAppointmentsByPeriodController,
      GetUserAppointmentsController getUserAppointmentsController) {}

  public static AppointmentsModule make(IAppointmentRepository appointmentsRepository,
      IBarberRepository barberRepository, IUserRepository userRepository) {

    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository, barberRepository, userRepository);

    var createAppointmentService = new CreateAppointmentService(appointmentsRepository, appointmentsUsecase);

    var getAppointmentsByDayService = new GetAppointmentsByDayService(appointmentsRepository, appointmentsUsecase);

    var getAppointmentsByPeriodService = new GetAppointmentsByPeriodService(appointmentsRepository,
        appointmentsUsecase);

    var getUserAppointmentsService = new GetUserAppointmentsService(appointmentsRepository, appointmentsUsecase);

    return new AppointmentsModule(createAppointmentService, getAppointmentsByDayService, getAppointmentsByPeriodService,
        getUserAppointmentsService, new CreateAppointmentController(createAppointmentService),
        new GetAppointmentsByDayController(getAppointmentsByDayService),
        new GetAppointmentsByPeriodController(getAppointmentsByPeriodService),
        new GetUserAppointmentsController(getUserAppointmentsService));
  }
}
