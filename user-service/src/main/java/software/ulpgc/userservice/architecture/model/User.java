package software.ulpgc.userservice.architecture.model;

import java.util.UUID;

public record User(UUID id, String name, String email, String username, String password) {
}
