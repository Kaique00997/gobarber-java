package com.gobarber;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

import com.gobarber.core.factories.UserFactory;
import com.gobarber.app.infra.http.routes.UsersRoute;
import com.gobarber.app.infra.database.JsonDatabaseServer;

public class Main {
  public static void main(String[] args) throws Exception {
    int port = 3333;
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

    var userRepository = new JsonDatabaseServer("database/database.json", "database/base-database.json");

    var userModule = UserFactory.make(userRepository);

    UsersRoute.register(server, userModule);

    server.setExecutor(null);
    server.start();
    System.out.println("Server running on http://localhost:" + port);
  }
}
