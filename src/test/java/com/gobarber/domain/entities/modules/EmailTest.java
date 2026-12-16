package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EmailTest {

  @Test
  void shouldNotCreateEmailWithBlankValue() {
    var result = new Email.Factory().create("");

    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreateEmailWithMoreThan320Characters() {
    var email = "a".repeat(321);

    var result = new Email.Factory().create(email);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreateEmailWithLocalPartLongerThan64Characters() {
    var email = "a".repeat(65) + "@doe.com";

    var result = new Email.Factory().create(email);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreateEmailWithDomainLongerThan255Characters() {
    var email = "john@" + "a".repeat(256) + ".com";

    var result = new Email.Factory().create(email);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreateEmailWithDomainPartLongerThan63Characters() {
    var email = "john@doe." + "a".repeat(64);

    var result = new Email.Factory().create(email);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldCreateValidEmail() {
    var email = "john@doe.com";

    var result = new Email.Factory().create(email);

    assertTrue(result.isRight());
    assertEquals(email, ((com.gobarber.domain.shared.Either.Right<?, Email>) result).value().value);
  }
}
