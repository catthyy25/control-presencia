package software.ulpgc.userservice.architecture.ports;

public interface EmployeeStore {
    void save(String id, String employee);
    boolean exists(String userId, String organizationId);
}
