package com.gobarber.domain.interfaces;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.gobarber.domain.entities.Appointments;

/**
 * Repository contract for Appointments persistence operations.
 */
public interface IAppointmentRepository {
  Optional<Appointments> findById(String id);
  Optional<Appointments> findByBarberIdAndDate(String barberId, Instant solicitedDate);
  List<Appointments> findAllBySolicitedDateBetween(Instant start, Instant end);
  List<Appointments> findAllByUserId(String userId);
  Appointments save(Appointments appointment);
}
