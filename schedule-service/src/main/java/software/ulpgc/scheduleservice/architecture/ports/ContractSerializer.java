package software.ulpgc.scheduleservice.architecture.ports;

import software.ulpgc.scheduleservice.architecture.model.Contract;

public interface ContractSerializer {
    String serialize(Contract contract);
}
