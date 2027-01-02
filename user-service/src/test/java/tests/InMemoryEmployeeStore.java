package tests;

import software.ulpgc.userservice.architecture.ports.EmployeeStore;

import java.util.Map;

public record InMemoryEmployeeStore(Map<String, String> employees) implements EmployeeStore {
    @Override
    public void save(String id, String employee) {
        employees.put(id, employee);
    }

    @Override
    public boolean exists(String userId, String organizationId) {
        return employees.values().stream().anyMatch(e -> e.contains(userId) && e.contains(organizationId));
    }
}
