package software.ulpgc.userservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.domain.UserValidator;
import software.ulpgc.userservice.architecture.operations.CreateUserOperation;
import software.ulpgc.userservice.architecture.ports.UserStore;
import software.ulpgc.userservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.userservice.infrastructure.adapters.persistence.SqlUserStore;
import software.ulpgc.userservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.userservice.infrastructure.adapters.security.Sha256PasswordHasher;
import software.ulpgc.userservice.infrastructure.adapters.serialization.JsonUserSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final UserStore users = new SqlUserStore(createRunner(), new MySqlDialect());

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
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }
}
