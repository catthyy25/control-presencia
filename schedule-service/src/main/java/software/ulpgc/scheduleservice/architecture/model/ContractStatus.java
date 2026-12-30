package software.ulpgc.scheduleservice.architecture.model;

import java.time.LocalDate;

public record ContractStatus(Contract contract, LocalDate date, ContractState state) {
    public boolean isActive() {
        return state == ContractState.Active;
    }
}
