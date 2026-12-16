
package com.gobarber.core.factories;

import com.gobarber.core.controllers.barbers.CreateBarberController;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.domain.usecases.BarbersUsecase;

public final class BarberFactory {
  private BarberFactory() {}

  public record BarberModule(CreateBarberService createBarberService, CreateBarberController createBarberController) {}

  public static BarberModule make(IBarberRepository barberRepository, IUserRepository userRepository) {

    var barbersUsecase = new BarbersUsecase(barberRepository, userRepository);
    var createBarberService = new CreateBarberService(barberRepository, barbersUsecase);
    var createBarberController = new CreateBarberController(createBarberService);

    return new BarberModule(createBarberService, createBarberController);
  }
}
