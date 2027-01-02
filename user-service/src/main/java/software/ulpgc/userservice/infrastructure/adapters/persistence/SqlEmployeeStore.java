package software.ulpgc.userservice.infrastructure.adapters.persistence;

import software.ulpgc.userservice.architecture.ports.EmployeeStore;

public class SqlEmployeeStore implements EmployeeStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlEmployeeStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createEmployeeTable());
    }

    @Override
    public void save(String id, String employee) {
        runner.run(dialect.saveEmployee(), id, employee);
    }

    @Override
    public boolean exists(String userId, String organizationId) {
        return runner.run(dialect.existsEmployee(), userId, organizationId).isPresent();
    }

    public interface SqlDialect {
        String createEmployeeTable();
        String saveEmployee();
        String existsEmployee();
    }
}
