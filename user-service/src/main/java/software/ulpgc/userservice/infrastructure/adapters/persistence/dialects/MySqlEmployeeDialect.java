package software.ulpgc.userservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlEmployeeStore;

public class MySqlEmployeeDialect implements SqlEmployeeStore.SqlDialect {
    @Override
    public String createEmployeeTable() {
        return "CREATE TABLE IF NOT EXISTS employees (id VARCHAR(36) PRIMARY KEY, data JSON NOT NULL)";
    }

    @Override
    public String saveEmployee() {
        return "INSERT INTO employees (id, data) VALUES (?, ?)";
    }

    @Override
    public String existsEmployee() {
        return "SELECT 1 FROM employees WHERE data ->> '$.userId' = ? AND data ->> '$.organizationId' = ?";
    }
}
