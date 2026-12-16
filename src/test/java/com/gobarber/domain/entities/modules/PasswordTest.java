package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordTest {

  @Test
  void shouldNotCreatePasswordWithBlankValue() {
    var result = new Password.Factory().create("");
    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreatePasswordWithLessThan8Characters() {
    var result = new Password.Factory().create("1234567");
    assertTrue(result.isLeft());
  }

  @Test
  void shouldNotCreatePasswordWithMoreThan128Characters() {
    var password = "a".repeat(129);
    var result = new Password.Factory().create(password);
    assertTrue(result.isLeft());
  }

  @Test
  void shouldCreatePasswordWith8Characters() {
    var result = new Password.Factory().create("12345678");
    assertTrue(result.isRight());
  }

  @Test
  void shouldCreatePasswordWith128Characters() {
    var password = "a".repeat(128);
    var result = new Password.Factory().create(password);
    assertTrue(result.isRight());
  }
}
