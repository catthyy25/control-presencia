package software.ulpgc.scheduleservice.architecture.ports;

import software.ulpgc.scheduleservice.architecture.model.Contract;

public interface ContractStore {
    void save(Contract contract);
}
