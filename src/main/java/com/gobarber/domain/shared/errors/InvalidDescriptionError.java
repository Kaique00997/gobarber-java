package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidDescriptionError extends AppError {

  public enum Reason {
    INVALID_DESCRIPTION
  }

  public InvalidDescriptionError(String description) {
    super(Reason.INVALID_DESCRIPTION, "Invalid description: " + description + ".");
  }
}
