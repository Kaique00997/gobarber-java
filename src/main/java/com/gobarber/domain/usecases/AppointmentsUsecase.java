package com.gobarber.domain.usecases;

import java.time.Instant;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;

/**
 * Reusable domain validation rules for Appointment operations.
 */
public class AppointmentsUsecase {
  private final IAppointmentRepository appointmentsRepository;

  public AppointmentsUsecase(IAppointmentRepository appointmentsRepository) {
    this.appointmentsRepository = appointmentsRepository;
  }

  public void checkAppointmentAlreadyExists(String barberId, Instant solicitedDate) {
    if (this.appointmentsRepository.findByBarberIdAndDate(barberId, solicitedDate).isPresent()) {
      throw AppointmentRepositoryError.barberAlreadyBooked(barberId, solicitedDate.toString());
    }
  }

  public Appointments checkAppointmentDoesNotExists(String id) {
    return this.appointmentsRepository.findById(id).orElseThrow(() -> AppointmentRepositoryError.notFound(id));
  }
}
