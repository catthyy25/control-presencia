package software.ulpgc.userservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.userservice.architecture.model.Employee;
import software.ulpgc.userservice.architecture.ports.EmployeeSerializer;

public class JsonEmployeeSerializer implements EmployeeSerializer {
    @Override
    public String serialize(Employee employee) {
        return new Gson().toJson(employee);
    }
}
