package com.gobarber.domain.usecases;

import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.shared.errors.BarberRepositoryError;
import com.gobarber.domain.shared.errors.UserRepositoryError;

/**
 * Reusable domain validation rules for Barber operations.
 */
public class BarbersUsecase {
  private final IBarberRepository barbersRepository;
  private final IUserRepository usersRepository;

  public BarbersUsecase(IBarberRepository barbersRepository, IUserRepository usersRepository) {
    this.barbersRepository = barbersRepository;
    this.usersRepository = usersRepository;
  }

  public User checkUserDoesNotExists(String userId) {
    if (userId == null || userId.isBlank()) {
      throw UserRepositoryError.notFound(userId);
    }

    return this.usersRepository.findById(userId).orElseThrow(() -> UserRepositoryError.notFound(userId));
  }

  public void checkBarberAlreadyExists(String userId) {
    if (this.barbersRepository.findByUserId(userId).isPresent()) {
      throw BarberRepositoryError.alreadyExistsByUserId(userId);
    }
  }

  public Barber checkBarberDoesNotExists(String id) {
    if (id == null || id.isBlank()) {
      throw BarberRepositoryError.notFound(id);
    }

    return this.barbersRepository.findById(id).orElseThrow(() -> BarberRepositoryError.notFound(id));
  }
}
