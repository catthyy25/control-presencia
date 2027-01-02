package software.ulpgc.userservice.architecture.model;

import java.util.UUID;

public record Organization(UUID id, String name, UUID ownerId) {
}
