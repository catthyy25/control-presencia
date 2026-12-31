package software.ulpgc.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.scheduleservice.architecture.ports.ContractStore;

public class SqlContractStore implements ContractStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlContractStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createContractTable());
    }

    @Override
    public void save(String id, String contract) {
        runner.run(dialect.saveContract(), id, contract);
    }

    public interface SqlDialect {
        String createContractTable();
        String saveContract();
    }
}
