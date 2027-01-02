package software.ulpgc.userservice.infrastructure.adapters.persistence;

import software.ulpgc.userservice.architecture.ports.UserStore;

public class SqlUserStore implements UserStore {
    private final SqlRunner runner;
    private final SqlDialect dialect;

    public SqlUserStore(SqlRunner runner, SqlDialect dialect) {
        this.runner = runner;
        this.dialect = dialect;
        runner.run(dialect.createUserTable());
    }

    @Override
    public void save(String id, String user) {
        runner.run(dialect.saveUser(), id, user);
    }

    @Override
    public boolean exists(String id) {
        return runner.run(dialect.existsUser(), id).isPresent();
    }

    @Override
    public boolean existsUsername(String username) {
        return runner.run(dialect.existsUsername(), username).isPresent();
    }

    @Override
    public boolean existsEmail(String email) {
        return runner.run(dialect.existsEmail(), email).isPresent();
    }

    public interface SqlDialect {
        String createUserTable();
        String saveUser();
        String existsUser();
        String existsUsername();
        String existsEmail();
    }
}
