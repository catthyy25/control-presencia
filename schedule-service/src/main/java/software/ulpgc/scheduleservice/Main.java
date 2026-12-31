package software.ulpgc.scheduleservice;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.domain.ContractValidator;
import software.ulpgc.scheduleservice.architecture.operations.CreateContractOperation;
import software.ulpgc.scheduleservice.architecture.operations.CreateTimetableOperation;
import software.ulpgc.scheduleservice.architecture.operations.RetrieveShiftsOperation;
import software.ulpgc.scheduleservice.architecture.ports.ContractStore;
import software.ulpgc.scheduleservice.architecture.ports.TimetableDeserializer;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;
import software.ulpgc.scheduleservice.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonContinuousTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonOnCallTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonRotatingTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonSplitTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.deserialization.JsonTimetableDeserializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.persistence.SqlContractStore;
import software.ulpgc.scheduleservice.infrastructure.adapters.persistence.SqlRunner;
import software.ulpgc.scheduleservice.infrastructure.adapters.persistence.SqlTimetableStore;
import software.ulpgc.scheduleservice.infrastructure.adapters.persistence.dialects.MySqlDialect;
import software.ulpgc.scheduleservice.infrastructure.adapters.serialization.JsonContractSerializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class Main {
    private static final SqlRunner runner = createRunner();
    private static final TimetableStore store = new SqlTimetableStore(runner, new MySqlDialect());
    private static final ContractStore contracts = new SqlContractStore(runner, new MySqlDialect());
    private static final TimetableDeserializer deserializer = new JsonTimetableDeserializer(Map.of(
            "Continuous", new JsonContinuousTimetableDeserializer(),
            "Split", new JsonSplitTimetableDeserializer(),
            "OnCall", new JsonOnCallTimetableDeserializer(),
            "Rotating", new JsonRotatingTimetableDeserializer()));

    static void main() {
        Javalin.create(Main::init).start(8080);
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
        config.routes.post("/timetables", c -> execute(c, key -> c.body(), new CreateTimetableOperation(store, deserializer)));
        config.routes.get("/timetables/{id}/shifts", c -> execute(c, new JavalinContextInput(c), new RetrieveShiftsOperation(store, deserializer)));
        config.routes.post("/contracts", c -> execute(c, new JavalinContextInput(c), new CreateContractOperation(
                contracts, store, new JsonContractSerializer(), new ContractValidator())));
        config.routes.exception(JsonParseException.class, (e, c) -> c.status(400).result("Invalid JSON"));
    }

    private static void execute(Context context, Operation.Input input, Operation operation) {
        Operation.Output output = operation.execute(input);
        context.result(output.result());
        context.status(output.status());
    }
}
