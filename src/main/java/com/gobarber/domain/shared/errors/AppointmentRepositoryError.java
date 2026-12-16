package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

/**
 * Domain error thrown when appointment repository constraints fail.
 */
public class AppointmentRepositoryError extends AppError {
  public enum Reason {
    ALREADY_BOOKED, NOT_FOUND
  }

  private AppointmentRepositoryError(Reason reason, String message, int status) {
    super(reason, message, status);
  }

  public static AppointmentRepositoryError alreadyBooked(String date) {
    return new AppointmentRepositoryError(Reason.ALREADY_BOOKED, "Appointment at \"" + date + "\" is already booked.",
        406);
  }

  public static AppointmentRepositoryError notFound(String id) {
    return new AppointmentRepositoryError(Reason.NOT_FOUND, "Appointment with ID: \"" + id + "\" does not exist.", 404);
  }

  public static AppointmentRepositoryError barberAlreadyBooked(String barberId, String date) {
    return new AppointmentRepositoryError(Reason.ALREADY_BOOKED,
        "Barber \"" + barberId + "\" already has an appointment at \"" + date + "\".", 406);
  }
}
