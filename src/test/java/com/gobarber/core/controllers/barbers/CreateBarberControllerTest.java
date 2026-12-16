
package com.gobarber.core.controllers.barbers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.core.factories.BarberFactory;
import com.gobarber.core.factories.UserFactory;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;

class CreateBarberControllerTest extends BaseTest<CreateBarberController> {
  private InMemoryBarberRepository barbersRepository;
  private InMemoryUserRepository usersRepository;
  private String registeredUserId;

  @BeforeEach
  void setUp() {
    barbersRepository = new InMemoryBarberRepository();
    usersRepository = new InMemoryUserRepository();

    var userModule = UserFactory.make(usersRepository);

    var userResult = userModule.createUserService()
        .handle(new com.gobarber.domain.services.users.CreateUserService.Request(name, email, password, location));

    registeredUserId = ((Either.Right<AppError, com.gobarber.domain.services.users.CreateUserService.Response>) userResult)
        .value().output().id();

    sut = BarberFactory.make(barbersRepository, usersRepository).createBarberController();
  }

  private HttpRequest validRequest(String userId) {
    return new HttpRequest(Map.of("name", barberName, "location", barberLocation, "description", description,
        "openAtNight", openAtNight.toString(), "openOnWeekends", openOnWeekends.toString(), "userId", userId));
  }

  @Test
  void shouldReturn201AndBarberResponseWhenRequestIsValid() {
    var response = sut.execute(validRequest(registeredUserId));

    assertEquals(201, response.statusCode());
    assertInstanceOf(CreateBarberService.Response.class, response.body());

    var data = (CreateBarberService.Response) response.body();

    assertNotNull(data.output().id());
    assertEquals(barberName, data.output().name());
    assertEquals(barberLocation, data.output().location());
    assertEquals(description, data.output().description());
    assertEquals(openAtNight, data.output().openAtNight());
    assertEquals(openOnWeekends, data.output().openOnWeekends());
    assertEquals(registeredUserId, data.output().userId());
  }

  @Test
  void shouldReturn404WhenUserDoesNotExist() {
    var response = sut.execute(validRequest("invalid-user-id"));

    assertEquals(404, response.statusCode());
  }

  @Test
  void shouldReturn406WhenUserAlreadyHasBarberRegistration() {
    sut.execute(validRequest(registeredUserId));

    var response = sut.execute(validRequest(registeredUserId));

    assertEquals(406, response.statusCode());
  }

  @Test
  void shouldReturn406WhenBarberNameIsInvalid() {
    var request = new HttpRequest(
        Map.of("name", invalidName, "location", barberLocation, "description", description, "openAtNight",
            openAtNight.toString(), "openOnWeekends", openOnWeekends.toString(), "userId", registeredUserId));

    var response = sut.execute(request);

    assertEquals(406, response.statusCode());
  }
}
