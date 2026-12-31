package software.ulpgc.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

public class SqlTimetableStore implements TimetableStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlTimetableStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createTimetableTable());
    }

    @Override
    public void save(String id, String timetable) {
        runner.run(dialect.save(), id, timetable);
    }

    @Override
    public String load(String id) {
        return runner.run(dialect.load(), id).orElse(null);
    }

    @Override
    public boolean exists(String id) {
        return runner.run(dialect.load(), id).isPresent();
    }

    public interface SqlDialect {
        String createTimetableTable();
        String save();
        String load();
    }
}
