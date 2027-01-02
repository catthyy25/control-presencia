package software.ulpgc.userservice.architecture.ports;

import software.ulpgc.userservice.architecture.model.Organization;

public interface OrganizationSerializer {
    String serialize(Organization organization);
}
