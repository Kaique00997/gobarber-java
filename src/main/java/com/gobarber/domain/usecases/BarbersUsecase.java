package com.gobarber.domain.usecases;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.shared.errors.BarberRepositoryError;

/**
 * Reusable domain validation rules for Barber operations.
 */
public class BarbersUsecase {
  private final IBarberRepository barbersRepository;

  public BarbersUsecase(IBarberRepository barbersRepository) {
    this.barbersRepository = barbersRepository;
  }

  public void checkBarberAlreadyExists(String userId) {
    if (this.barbersRepository.findByUserId(userId).isPresent()) {
      throw BarberRepositoryError.alreadyExistsByUserId(userId);
    }
  }

  public Barber checkBarberDoesNotExists(String id) {
    return this.barbersRepository.findById(id).orElseThrow(() -> BarberRepositoryError.notFound(id));
  }
}
