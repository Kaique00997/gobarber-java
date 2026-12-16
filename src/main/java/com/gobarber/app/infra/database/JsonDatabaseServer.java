package com.gobarber.app.infra.database;

import java.nio.file.StandardCopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.domain.entities.User;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

public class JsonDatabaseServer implements IUserRepository {
  private final Path filePath;
  private final Path baseFilePath;
  private final User.Factory userFactory = new User.Factory();

  public JsonDatabaseServer(String path, String basePath) {
    this.filePath = Path.of(path);
    this.baseFilePath = (basePath != null && !basePath.isBlank()) ? Path.of(basePath) : null;

    initFile();
  }

  public JsonDatabaseServer(String path) {
    this(path, null);
  }

  private void initFile() {
    try {
      if (filePath.getParent() != null) {
        Files.createDirectories(filePath.getParent());
      }

      if (!Files.exists(filePath)) {
        if (baseFilePath != null && Files.exists(baseFilePath)) {
          Files.copy(baseFilePath, filePath, StandardCopyOption.REPLACE_EXISTING);
        } else {
          Files.writeString(filePath, "[]");
        }
      }
    } catch (Exception exception) {
      throw new RuntimeException("Erro ao inicializar arquivo JSON", exception);
    }
  }

  private List<User> readAll() {
    try {
      String content = Files.readString(filePath).trim();
      List<User> users = new LinkedList<>();

      if (content.equals("[]") || content.isBlank())
        return users;

      Matcher matcher = Pattern.compile("\\{([^}]+)\\}").matcher(content);

      while (matcher.find()) {
        String object = matcher.group(1);
        String name = extractField(object, "name");
        String email = extractField(object, "email");
        String password = extractField(object, "password");
        String location = extractField(object, "location");

        var result = userFactory.create(new User.CreateProps(name, email, password, location));

        if (result instanceof Either.Right<AppError, User> right) {
          users.add(right.value());
        }
      }

      return users;
    } catch (Exception exception) {
      throw new RuntimeException("Erro ao ler JSON", exception);
    }
  }

  private void writeAll(List<User> users) {
    try {
      StringBuilder buildString = new StringBuilder("[\n");

      for (int i = 0; i < users.size(); i++) {
        User allUsers = users.get(i);

        buildString.append(String.format(
            "  {\"id\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"password\":\"%s\",\"location\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}",
            allUsers.getId(), allUsers.name.value, allUsers.email, allUsers.password, allUsers.location,
            allUsers.getCreatedAt(), allUsers.getUpdatedAt()));

        if (i < users.size() - 1)
          buildString.append(",");

        buildString.append("\n");
      }

      buildString.append("]");

      Files.writeString(filePath, buildString.toString());
    } catch (Exception exception) {
      throw new RuntimeException("Erro ao salvar JSON", exception);
    }
  }

  @Override
  public Optional<User> findById(String id) {
    return readAll().stream().filter(user -> user.getId().equals(id)).findFirst();
  }

  @Override
  public Optional<User> findByEmail(String email) {
    return readAll().stream().filter(user -> user.email.equals(email)).findFirst();
  }

  @Override
  public User save(User user) {
    List<User> users = readAll();

    users.add(user);

    writeAll(users);

    return user;
  }

  private String extractField(String json, String key) {
    Matcher field = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);

    return field.find() ? field.group(1) : null;
  }
}
