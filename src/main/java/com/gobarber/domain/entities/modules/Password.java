package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.interfaces.ValueObjectFactory;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidPasswordError;

public class Password extends ValueObject<String> {
  private static final int MIN_LENGTH = 8;
  private static final int MAX_LENGTH = 128;

  private Password(String password) {
    super(password);
  }

  public static class Factory implements ValueObjectFactory<Password, String> {
    @Override
    public Either<InvalidPasswordError, Password> create(String password) {
      if (password == null || password.isBlank()) {
        return Either.left(InvalidPasswordError.empty());
      }

      String trimmed = password.trim();

      if (trimmed.length() < MIN_LENGTH) {
        return Either.left(InvalidPasswordError.tooShort(MIN_LENGTH));
      }

      if (trimmed.length() > MAX_LENGTH) {
        return Either.left(InvalidPasswordError.tooLong(MAX_LENGTH));
      }

      return Either.right(new Password(trimmed));
    }
  }
}
