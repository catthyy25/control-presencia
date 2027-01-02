package software.ulpgc.userservice.infrastructure.adapters.persistence;

import software.ulpgc.userservice.architecture.ports.OrganizationStore;

public class SqlOrganizationStore implements OrganizationStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlOrganizationStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createOrganizationTable());
    }

    @Override
    public void save(String id, String organization) {
        runner.run(dialect.saveOrganization(), id, organization);
    }

    @Override
    public boolean exists(String id) {
        return runner.run(dialect.existsOrganization(), id).isPresent();
    }

    public interface SqlDialect {
        String createOrganizationTable();
        String saveOrganization();
        String existsOrganization();
    }
}
