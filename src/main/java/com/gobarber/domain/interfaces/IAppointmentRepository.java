package com.gobarber.domain.interfaces;

import java.time.Instant;
import java.util.Optional;

import com.gobarber.domain.entities.Appointments;

/**
 * Repository contract for Appointments persistence operations.
 */
public interface IAppointmentRepository {
  Optional<Appointments> findById(String id);
  Optional<Appointments> findByBarberIdAndDate(String barberId, Instant solicitedDate);
  Appointments save(Appointments appointment);
}
