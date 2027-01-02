package software.ulpgc.userservice.architecture.ports;

import software.ulpgc.userservice.architecture.model.Employee;

public interface EmployeeSerializer {
    String serialize(Employee employee);
}
