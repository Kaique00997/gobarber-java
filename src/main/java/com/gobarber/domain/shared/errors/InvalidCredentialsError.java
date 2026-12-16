package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;
/**
 * Domain error returned when authentication fails due to invalid email or
 * password.
 */
public class InvalidCredentialsError extends AppError {
  public enum Reason {
    INVALID_CREDENTIALS
  }

  public InvalidCredentialsError(Reason reason, String message) {
    super(reason, message);
  }
  /**
   * Creates a standard error instance for invalid login credentials.
   *
   * @return an InvalidCredentialsError instance.
   */
  public static InvalidCredentialsError invalidCredentials() {
    return new InvalidCredentialsError(Reason.INVALID_CREDENTIALS, "Invalid email or password.");
  }

}
