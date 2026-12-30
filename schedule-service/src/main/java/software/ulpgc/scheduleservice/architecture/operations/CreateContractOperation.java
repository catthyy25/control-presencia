package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.ports.ContractStore;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.time.LocalDate;
import java.util.UUID;

public class CreateContractOperation implements Operation {
    private final ContractStore contracts;
    private final TimetableStore timetables;

    public CreateContractOperation(ContractStore contracts, TimetableStore timetables) {
        this.contracts = contracts;
        this.timetables = timetables;
    }

    @Override
    public Output execute(Input input) {
        if (!timetables.exists(input.get("timetableId"))) return new Response(404, "Timetable not found".getBytes());
        Contract contract = contractFrom(input);
        contracts.save(contract);
        return new Response(201, contract.id().toString().getBytes());
    }

    private Contract contractFrom(Input input) {
        return new Contract(
                UUID.randomUUID(),
                UUID.fromString(input.get("employeeId")),
                UUID.fromString(input.get("organizationId")),
                LocalDate.parse(input.get("start")),
                LocalDate.parse(input.get("end")),
                timetables.load(input.get("timetableId")));
    }
}
