package com.gobarber.app.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.gobarber.domain.services.users.CreateUserService;
import com.gobarber.domain.services.users.AuthenticateUserService;

public final class JsonMapper {
  private JsonMapper() {}

  public static Map<String, String> parseBody(String json) {
    Map<String, String> map = new HashMap<>();

    if (json == null || json.isBlank())
      return map;

    Matcher matcher = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"").matcher(json);

    while (matcher.find()) {
      map.put(matcher.group(1), matcher.group(2));
    }

    return map;
  }

  public static String toJson(Object body) {
    if (body instanceof CreateUserService.Response response) {
      var user = response.output();

      return String.format(
          "{\"user\":{\"id\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"location\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"},\"token\":\"%s\"}",
          user.id(), user.name(), user.email(), user.location(), user.createdAt(), user.updatedAt(), response.token());
    }

    if (body instanceof AuthenticateUserService.Response response) {
      var user = response.output();
      return String.format(
          "{\"user\":{\"id\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"location\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"},\"token\":\"%s\"}",
          user.id(), user.name(), user.email(), user.location(), user.createdAt(), user.updatedAt(), response.token());
    }

    if (body instanceof Map<?, ?> map) {
      return String.format("{\"error\":\"%s\"}", map.get("error"));
    }

    return "{}";
  }
}
