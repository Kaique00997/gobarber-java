package com.gobarber.inmemory;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;

/**
 * In-memory implementation of IAppointmentRepository for unit testing.
 */
public class InMemoryAppointmentRepository implements IAppointmentRepository {
  public final List<Appointments> items = new LinkedList<>();

  @Override
  public Optional<Appointments> findById(String id) {
    return items.stream().filter(appointment -> Objects.equals(appointment.getId(), id)).findFirst();
  }

  @Override
  public Optional<Appointments> findByBarberIdAndDate(String barberId, Instant solicitedDate) {
    return items.stream().filter(appointment -> Objects.equals(appointment.barberId, barberId)
        && Objects.equals(appointment.solicitedDate, solicitedDate)).findFirst();
  }

  @Override
  public List<Appointments> findAllBySolicitedDateBetween(Instant start, Instant end) {
    List<Appointments> appointments = new LinkedList<>();

    for (Appointments appointment : items) {
      if (!appointment.solicitedDate.isBefore(start) && appointment.solicitedDate.isBefore(end)) {
        appointments.add(appointment);
      }
    }

    return appointments;
  }
  

  @Override
  public Appointments save(Appointments appointment) {
    items.add(appointment);
    return appointment;
  }

  @Override
  public List<Appointments> findAllByUserId(String userId) {
    List<Appointments> appointments = new LinkedList<>();

    for (Appointments appointment : items) {
      if (Objects.equals(appointment.userId, userId)) {
        appointments.add(appointment);
      }
    }

    return appointments;
  }

}
