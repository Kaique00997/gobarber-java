package com.gobarber.shared;

import java.time.Instant;

import com.gobarber.domain.entities.User;

public abstract class BaseTest<S> {
  protected S sut;

  protected final String name = "John Doe";
  protected final String email = "john@doe.com";
  protected final String password = "johndoe";
  protected final String location = "Somewhere Over the Rainbow";
  protected final String newName = "Jane Doe";
  protected final String newPassword = "janedoe";
  protected final String newLocation = "Somewhere Over the Clouds";
  protected final String invalidName = "Jo";
  protected final String barberName = "John Barber";
  protected final String barberLocation = "Somewhere Over the Rainbow";
  protected final String description = "I am a barber with a piano";
  protected final Boolean openAtNight = true;
  protected final Boolean openOnWeekends = true;
  protected final String userId = "user-123-456";
  protected final String newBarberName = "Jane Doe";
  protected final String newBarberLocation = "Somewhere Over the Clouds";
  protected final String newDescription = "I am a barber with a guitar";
  protected final String barberId = "barber-123-456";
  protected final Instant createdAt = Instant.parse("2024-06-01T14:30:00Z");
    protected final Instant updatedAt = Instant.parse("2024-06-02T14:30:00Z");
    protected final Instant solicitedDate = Instant.parse("2024-06-03T14:30:00Z");
    protected final Instant newSolicitedDate = Instant.parse("2024-06-10T09:00:00Z");
    protected final Instant invalidSolicitedDate = Instant.parse("2024-05-01T14:30:00Z");
}
