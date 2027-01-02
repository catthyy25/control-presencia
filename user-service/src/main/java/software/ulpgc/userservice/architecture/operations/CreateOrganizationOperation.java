package software.ulpgc.userservice.architecture.operations;

import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.model.Organization;
import software.ulpgc.userservice.architecture.ports.OrganizationSerializer;
import software.ulpgc.userservice.architecture.ports.OrganizationStore;
import software.ulpgc.userservice.architecture.ports.UserStore;

import java.util.UUID;

public class CreateOrganizationOperation implements Operation {
    private final OrganizationStore organizations;
    private final UserStore users;
    private final OrganizationSerializer serializer;

    public CreateOrganizationOperation(OrganizationStore organizations, UserStore users, OrganizationSerializer serializer) {
        this.organizations = organizations;
        this.users = users;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (isBlank(input.get("name"))) return new Response(400, "Required fields are missing".getBytes());
        if (!users.exists(input.get("ownerId"))) return new Response(404, "User not found".getBytes());
        return save(organizationFrom(input));
    }

    private Output save(Organization organization) {
        organizations.save(organization.id().toString(), serializer.serialize(organization));
        return new Response(201, organization.id().toString().getBytes());
    }

    private Organization organizationFrom(Input input) {
        return new Organization(UUID.randomUUID(), input.get("name"), UUID.fromString(input.get("ownerId")));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
