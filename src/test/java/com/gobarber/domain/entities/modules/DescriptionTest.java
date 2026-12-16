package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DescriptionTest {

  @Test
  void shouldNotCreateDescriptionWithTooFewCharacters() {
    var description = "a";
    var result = new Description.Factory().create(description);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreateDescriptionWithTooManyCharacters() {
    var description = "a".repeat(513);
    var result = new Description.Factory().create(description);

    assertTrue(result.isLeft());
  }

  @Test
  void shouldCreateValidDescription() {
    var description = "This is a really good place, please believe me :)";
    var result = new Description.Factory().create(description);

    assertTrue(result.isRight());

    assertEquals(description, ((com.gobarber.domain.shared.Either.Right<?, Description>) result).value().value);
  }
}
