// package com.gobarber.app.infra.http.routes;
//
// import com.sun.net.httpserver.HttpServer;
// import java.nio.charset.StandardCharsets;
// import java.util.Map;
//
// import com.gobarber.core.factories.UserFactory;
//
// import com.gobarber.app.ports.HttpRequest;
// import com.gobarber.app.ports.HttpResponse;
//
// import com.gobarber.app.utils.JsonMapper;
//
// public class UsersRoute {
//   public static void register(HttpServer server, UserFactory.UserModule userModule) {
//     server.createContext("/users", exchange -> {
//       try {
//         if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
//           sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
//
//           return;
//         }
//
//         String rawBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
//         Map<String, String> parsedBody = JsonMapper.parseBody(rawBody);
//
//         HttpResponse response = userModule.createUserController().execute(new HttpRequest(parsedBody));
//         String jsonResponse = JsonMapper.toJson(response.body());
//
//         sendJson(exchange, response.statusCode(), jsonResponse);
//
//       } catch (Exception exception) {
//         sendJson(exchange, 500, "{\"error\":\"Internal Server Error\"}");
//       }
//     });
//   }
//
//   private static void sendJson(com.sun.net.httpserver.HttpExchange exchange, int status, String json)
//       throws java.io.IOException {
//     byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
//
//     exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
//     exchange.sendResponseHeaders(status, bytes.length);
//     exchange.getResponseBody().write(bytes);
//     exchange.close();
//   }
// }

package com.gobarber.app.infra.http.routes;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.app.utils.JsonMapper;
import com.gobarber.core.bases.Controller;
import com.gobarber.core.factories.UserFactory;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class UsersRoute {
  public static void register(HttpServer server, UserFactory.UserModule userModule) {
    server.createContext("/users", exchange -> handlePost(exchange, userModule.createUserController()));
    server.createContext("/sessions", exchange -> handlePost(exchange, userModule.authenticateUserController()));
  }

  private static void handlePost(HttpExchange exchange, Controller<?> controller) throws IOException {
    try {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        return;
      }

      String rawBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      Map<String, String> parsedBody = JsonMapper.parseBody(rawBody);

      HttpResponse response = controller.execute(new HttpRequest(parsedBody));
      String jsonResponse = JsonMapper.toJson(response.body());

      sendJson(exchange, response.statusCode(), jsonResponse);

    } catch (Exception exception) {
      exception.printStackTrace();
      sendJson(exchange, 500, "{\"error\":\"Internal Server Error\"}");
    }
  }

  private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
    exchange.sendResponseHeaders(status, bytes.length);
    exchange.getResponseBody().write(bytes);
    exchange.close();
  }
}
