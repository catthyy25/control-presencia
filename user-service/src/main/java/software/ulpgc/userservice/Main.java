package software.ulpgc.userservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.domain.UserValidator;
import software.ulpgc.userservice.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.userservice.architecture.operations.CreateOrganizationOperation;
import software.ulpgc.userservice.architecture.operations.CreateUserOperation;
import software.ulpgc.userservice.architecture.ports.EmployeeStore;
import software.ulpgc.userservice.architecture.ports.OrganizationStore;
import software.ulpgc.userservice.architecture.ports.UserStore;
import software.ulpgc.userservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlEmployeeStore;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlOrganizationStore;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlUserStore;
import software.ulpgc.userservice.infrastructure.adapters.persistence.dialects.MySqlEmployeeDialect;
import software.ulpgc.userservice.infrastructure.adapters.persistence.dialects.MySqlOrganizationDialect;
import software.ulpgc.userservice.infrastructure.adapters.persistence.dialects.MySqlUserDialect;
import software.ulpgc.userservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonEmployeeSerializer;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonOrganizationSerializer;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final SqlRunner runner = createRunner();
    private static final UserStore users = new SqlUserStore(runner, new MySqlUserDialect());
    private static final OrganizationStore organizations = new SqlOrganizationStore(runner, new MySqlOrganizationDialect());
    private static final EmployeeStore employees = new SqlEmployeeStore(runner, new MySqlEmployeeDialect());

    static void main() {
        Javalin.create(Main::init).start(8081);
    }

    private static SqlRunner createRunner() {
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3307/control_presencia",
                    System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
            return new SqlRunner(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void init(JavalinConfig config) {
        config.routes.post("/users", c -> execute(c, new CreateUserOperation(
                users, new JsonUserSerializer(), new Sha256PasswordHasher(), new UserValidator())));
        config.routes.post("/organizations", c -> execute(c, new CreateOrganizationOperation(
                organizations, users, new JsonOrganizationSerializer())));
        config.routes.post("/employees", c -> execute(c, new CreateEmployeeOperation(
                employees, users, organizations, new JsonEmployeeSerializer())));
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}
