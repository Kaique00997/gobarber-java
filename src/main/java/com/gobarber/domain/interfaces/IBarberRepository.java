package com.gobarber.domain.interfaces;

import java.util.Optional;

import com.gobarber.domain.entities.Barber;

/**
 * Repository contract for Barber persistence operations.
 */
public interface IBarberRepository {
  Optional<Barber> findById(String id);
  Optional<Barber> findByUserId(String userId);
  Barber save(Barber barber);
}
