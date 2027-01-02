package software.ulpgc.userservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlOrganizationStore;

public class MySqlOrganizationDialect implements SqlOrganizationStore.SqlDialect {
    @Override
    public String createOrganizationTable() {
        return "CREATE TABLE IF NOT EXISTS organizations (id VARCHAR(36) PRIMARY KEY, data JSON NOT NULL)";
    }

    @Override
    public String saveOrganization() {
        return "INSERT INTO organizations (id, data) VALUES (?, ?)";
    }

    @Override
    public String existsOrganization() {
        return "SELECT 1 FROM organizations WHERE id = ?";
    }
}
