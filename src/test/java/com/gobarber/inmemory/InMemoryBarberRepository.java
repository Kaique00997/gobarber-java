package com.gobarber.inmemory;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.interfaces.IBarberRepository;

/**
 * In-memory implementation of IBarberRepository for unit testing.
 */
public class InMemoryBarberRepository implements IBarberRepository {
  public final List<Barber> items = new LinkedList<>();

  @Override
  public Optional<Barber> findById(String id) {
    return items.stream().filter(barber -> Objects.equals(barber.getId(), id)).findFirst();
  }

  @Override
  public Optional<Barber> findByUserId(String userId) {
    return items.stream().filter(barber -> Objects.equals(barber.userId, userId)).findFirst();
  }

  @Override
  public Barber save(Barber barber) {
    items.add(barber);
    return barber;
  }
}
