
package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.interfaces.ValueObjectFactory;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidEmailError;

public class Email extends ValueObject<String> {
  private Email(String email) {
    super(email);
  }

  public static class Factory implements ValueObjectFactory<Email, String> {
    @Override
    public Either<InvalidEmailError, Email> create(String email) {
      if (email == null || email.isBlank()) {
        return Either.left(InvalidEmailError.empty());
      }

      String trimmed = email.trim();

      if (trimmed.length() > 320) {
        return Either.left(InvalidEmailError.tooLong());
      }

      String[] parts = trimmed.split("@", -1);

      if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
        return Either.left(InvalidEmailError.invalidFormat());
      }

      String localPart = parts[0];
      String domain = parts[1];

      if (localPart.length() > 64) {
        return Either.left(InvalidEmailError.localPartTooLong());
      }

      if (domain.length() > 255) {
        return Either.left(InvalidEmailError.domainTooLong());
      }

      for (String label : domain.split("\\.", -1)) {
        if (label.isEmpty() || label.length() > 63) {
          return Either.left(InvalidEmailError.invalidDomain());
        }
      }

      return Either.right(new Email(trimmed));
    }
  }
}
