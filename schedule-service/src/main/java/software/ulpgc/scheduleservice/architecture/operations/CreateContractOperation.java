package software.ulpgc.scheduleservice.architecture.operations;

import software.ulpgc.scheduleservice.architecture.Operation;
import software.ulpgc.scheduleservice.architecture.domain.ContractValidator;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.ports.ContractSerializer;
import software.ulpgc.scheduleservice.architecture.ports.ContractStore;
import software.ulpgc.scheduleservice.architecture.ports.TimetableStore;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class CreateContractOperation implements Operation {
    private final ContractStore contracts;
    private final TimetableStore timetables;
    private final ContractSerializer serializer;
    private final ContractValidator validator;

    public CreateContractOperation(ContractStore contracts, TimetableStore timetables, ContractSerializer serializer, ContractValidator validator) {
        this.contracts = contracts;
        this.timetables = timetables;
        this.serializer = serializer;
        this.validator = validator;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> error = validator.errorIn(input);
        return error.isPresent() ? new Response(400, error.get().getBytes()) : createFrom(input);
    }

    private Output createFrom(Input input) {
        if (!timetables.exists(input.get("timetableId"))) return new Response(404, "Timetable not found".getBytes());
        return save(contractFrom(input));
    }

    private Output save(Contract contract) {
        contracts.save(contract.id().toString(), serializer.serialize(contract));
        return new Response(201, contract.id().toString().getBytes());
    }

    private Contract contractFrom(Input input) {
        return new Contract(
                UUID.randomUUID(),
                UUID.fromString(input.get("employeeId")),
                UUID.fromString(input.get("organizationId")),
                LocalDate.parse(input.get("start")),
                LocalDate.parse(input.get("end")),
                UUID.fromString(input.get("timetableId")));
    }
}
