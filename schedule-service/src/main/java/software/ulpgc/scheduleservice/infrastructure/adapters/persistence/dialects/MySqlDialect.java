package software.ulpgc.scheduleservice.infrastructure.adapters.persistence.dialects;

import software.ulpgc.scheduleservice.infrastructure.adapters.persistence.SqlTimetableStore;

public class MySqlDialect implements SqlTimetableStore.SqlDialect {
    @Override
    public String createTimetableTable() {
        return "CREATE TABLE IF NOT EXISTS timetables (id VARCHAR(36) PRIMARY KEY, data JSON NOT NULL)";
    }

    @Override
    public String save() {
        return "INSERT INTO timetables (id, data) VALUES (?, ?)";
    }

    @Override
    public String load() {
        return "SELECT data FROM timetables WHERE id = ?";
    }
}
