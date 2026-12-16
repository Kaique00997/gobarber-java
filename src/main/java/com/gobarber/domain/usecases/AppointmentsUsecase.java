package com.gobarber.domain.usecases;

import java.time.Instant;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.UserRepositoryError;

/**
 * Reusable domain validation rules for Appointment operations.
 */
public class AppointmentsUsecase {
  private final IAppointmentRepository appointmentsRepository;
  private final IBarberRepository barbersRepository;
  private final IUserRepository usersRepository;

  public AppointmentsUsecase(IAppointmentRepository appointmentsRepository, IBarberRepository barbersRepository,
      IUserRepository usersRepository) {
    this.appointmentsRepository = appointmentsRepository;
    this.barbersRepository = barbersRepository;
    this.usersRepository = usersRepository;
  }

  public Barber checkBarberDoesNotExists(String barberId) {
    if (barberId == null || barberId.isBlank()) {
      throw BarberRepositoryError.notFound(barberId);
    }

    return this.barbersRepository.findById(barberId).orElseThrow(() -> BarberRepositoryError.notFound(barberId));
  }

  public User checkUserDoesNotExists(String userId) {
    if (userId == null || userId.isBlank()) {
      throw UserRepositoryError.notFound(userId);
    }

    return this.usersRepository.findById(userId).orElseThrow(() -> UserRepositoryError.notFound(userId));
  }

  public void checkAppointmentAlreadyExists(String barberId, Instant solicitedDate) {
    if (this.appointmentsRepository.findByBarberIdAndDate(barberId, solicitedDate).isPresent()) {
      throw AppointmentRepositoryError.barberAlreadyBooked(barberId, solicitedDate.toString());
    }
  }

  public Appointments checkAppointmentDoesNotExists(String id) {
    if (id == null || id.isBlank()) {
      throw AppointmentRepositoryError.notFound(id);
    }

    return this.appointmentsRepository.findById(id).orElseThrow(() -> AppointmentRepositoryError.notFound(id));
  }
}
