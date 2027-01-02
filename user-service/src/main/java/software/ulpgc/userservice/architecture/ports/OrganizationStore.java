package software.ulpgc.userservice.architecture.ports;

public interface OrganizationStore {
    void save(String id, String organization);
    boolean exists(String id);
}
