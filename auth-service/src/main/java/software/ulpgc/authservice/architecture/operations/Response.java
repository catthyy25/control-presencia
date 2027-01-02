package software.ulpgc.authservice.architecture.operations;

import software.ulpgc.authservice.architecture.Operation;

public record Response(int status, byte[] result) implements Operation.Output {
}
