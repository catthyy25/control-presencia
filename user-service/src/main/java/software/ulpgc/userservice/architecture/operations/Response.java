package software.ulpgc.userservice.architecture.operations;

import software.ulpgc.userservice.architecture.Operation;

public record Response(int status, byte[] result) implements Operation.Output {
}
