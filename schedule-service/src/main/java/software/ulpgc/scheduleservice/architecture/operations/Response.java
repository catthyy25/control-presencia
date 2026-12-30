package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;

public record Response(int status, byte[] result) implements Operation.Output {
}
