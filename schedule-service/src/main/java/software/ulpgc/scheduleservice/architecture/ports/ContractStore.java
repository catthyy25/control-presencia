package software.ulpgc.scheduleservice.architecture.ports;

public interface ContractStore {
    void save(String id, String contract);
}
