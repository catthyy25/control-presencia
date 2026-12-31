package software.ulpgc.scheduleservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.scheduleservice.architecture.model.Contract;
import software.ulpgc.scheduleservice.architecture.ports.ContractSerializer;
import software.ulpgc.scheduleservice.infrastructure.adapters.dtos.ContractDto;

public class JsonContractSerializer implements ContractSerializer {
    @Override
    public String serialize(Contract contract) {
        return new Gson().toJson(ContractDto.of(contract));
    }
}
