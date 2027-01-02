package tests;

import software.ulpgc.userservice.architecture.ports.OrganizationStore;

import java.util.Map;

public record InMemoryOrganizationStore(Map<String, String> organizations) implements OrganizationStore {
    @Override
    public void save(String id, String organization) {
        organizations.put(id, organization);
    }

    @Override
    public boolean exists(String id) {
        return organizations.containsKey(id);
    }
}
