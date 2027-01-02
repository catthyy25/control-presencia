package software.ulpgc.userservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlUserStore;

public class MySqlUserDialect implements SqlUserStore.SqlDialect {
    @Override
    public String createUserTable() {
        return """
                CREATE TABLE IF NOT EXISTS users (
                    id VARCHAR(36) PRIMARY KEY,
                    data JSON NOT NULL,
                    username VARCHAR(20) AS (data ->> '$.username') STORED UNIQUE
                )
                """;
    }

    @Override
    public String saveUser() {
        return "INSERT INTO users (id, data) VALUES (?, ?)";
    }

    @Override
    public String existsUser() {
        return "SELECT 1 FROM users WHERE id = ?";
    }

    @Override
    public String existsUsername() {
        return "SELECT 1 FROM users WHERE username = ?";
    }

    @Override
    public String existsEmail() {
        return "SELECT 1 FROM users WHERE LOWER(data ->> '$.email') = LOWER(?)";
    }
}
