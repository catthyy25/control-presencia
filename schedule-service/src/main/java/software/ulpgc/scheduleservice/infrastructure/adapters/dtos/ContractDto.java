package software.ulpgc.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.scheduleservice.architecture.model.Contract;

public record ContractDto(String id, String employeeId, String organizationId, String start, String end, String timetableId) {
    public static ContractDto of(Contract contract) {
        return new ContractDto(
                contract.id().toString(),
                contract.employeeId().toString(),
                contract.organizationId().toString(),
                contract.start().toString(),
                contract.end().toString(),
                contract.timetableId().toString());
    }
}
