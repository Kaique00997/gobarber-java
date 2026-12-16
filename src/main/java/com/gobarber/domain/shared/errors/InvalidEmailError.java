
package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidEmailError extends AppError {
  public enum Reason {
    EMPTY_OR_BLANK,
    TOO_LONG,
    INVALID_FORMAT,
    LOCAL_PART_TOO_LONG,
    DOMAIN_TOO_LONG,
    INVALID_DOMAIN
  }

  public InvalidEmailError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidEmailError empty() {
    return new InvalidEmailError(
        Reason.EMPTY_OR_BLANK,
        "Email cannot be empty or blank.");
  }

  public static InvalidEmailError tooLong() {
    return new InvalidEmailError(
        Reason.TOO_LONG,
        "Email cannot exceed 320 characters.");
  }

  public static InvalidEmailError invalidFormat() {
    return new InvalidEmailError(
        Reason.INVALID_FORMAT,
        "Invalid email format.");
  }

  public static InvalidEmailError localPartTooLong() {
    return new InvalidEmailError(
        Reason.LOCAL_PART_TOO_LONG,
        "Email local part cannot exceed 64 characters.");
  }

  public static InvalidEmailError domainTooLong() {
    return new InvalidEmailError(
        Reason.DOMAIN_TOO_LONG,
        "Email domain cannot exceed 255 characters.");
  }

  public static InvalidEmailError invalidDomain() {
    return new InvalidEmailError(
        Reason.INVALID_DOMAIN,
        "Email domain labels must contain between 1 and 63 characters.");
  }
}
