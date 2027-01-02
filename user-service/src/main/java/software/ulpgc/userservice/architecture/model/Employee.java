package software.ulpgc.userservice.architecture.model;

import java.util.UUID;

public record Employee(UUID id, UUID userId, UUID organizationId, String role, String phone) {
}
