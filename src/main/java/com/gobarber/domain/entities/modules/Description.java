package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.interfaces.ValueObjectFactory;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidDescriptionError;

public class Description extends ValueObject<String> {

  private Description(String description) {
    super(description);
  }

  public static class Factory implements ValueObjectFactory<Description, String> {

    @Override
    public Either<InvalidDescriptionError, Description> create(String description) {
      if (description == null || description.isEmpty() || description.length() < 32 || description.length() > 512) {
        return Either.left(new InvalidDescriptionError(description));
      }

      return Either.right(new Description(description));
    }
  }
}
