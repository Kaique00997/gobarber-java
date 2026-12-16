package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidPasswordError extends AppError {
  public enum Reason {
    EMPTY_OR_BLANK, TOO_SHORT, TOO_LONG
  }

  public InvalidPasswordError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidPasswordError empty() {
    return new InvalidPasswordError(Reason.EMPTY_OR_BLANK, "Password cannot be empty or blank.");
  }

  public static InvalidPasswordError tooShort(int minLength) {
    return new InvalidPasswordError(Reason.TOO_SHORT, "Password must contain at least " + minLength + " characters.");
  }

  public static InvalidPasswordError tooLong(int maxLength) {
    return new InvalidPasswordError(Reason.TOO_LONG, "Password cannot exceed " + maxLength + " characters.");
  }
}
