package software.ulpgc.userservice.architecture.operations;

import software.ulpgc.userservice.architecture.Operation;
import software.ulpgc.userservice.architecture.model.Employee;
import software.ulpgc.userservice.architecture.ports.EmployeeSerializer;
import software.ulpgc.userservice.architecture.ports.EmployeeStore;
import software.ulpgc.userservice.architecture.ports.OrganizationStore;
import software.ulpgc.userservice.architecture.ports.UserStore;

import java.util.UUID;

public class CreateEmployeeOperation implements Operation {
    private final EmployeeStore employees;
    private final UserStore users;
    private final OrganizationStore organizations;
    private final EmployeeSerializer serializer;

    public CreateEmployeeOperation(EmployeeStore employees, UserStore users, OrganizationStore organizations, EmployeeSerializer serializer) {
        this.employees = employees;
        this.users = users;
        this.organizations = organizations;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (isBlank(input.get("role")) || isBlank(input.get("phone"))) return new Response(400, "Required fields are missing".getBytes());
        if (!users.exists(input.get("userId"))) return new Response(404, "User not found".getBytes());
        if (!organizations.exists(input.get("organizationId"))) return new Response(404, "Organization not found".getBytes());
        if (employees.exists(input.get("userId"), input.get("organizationId"))) return new Response(409, "Employee already exists".getBytes());
        return save(employeeFrom(input));
    }

    private Output save(Employee employee) {
        employees.save(employee.id().toString(), serializer.serialize(employee));
        return new Response(201, employee.id().toString().getBytes());
    }

    private Employee employeeFrom(Input input) {
        return new Employee(UUID.randomUUID(), UUID.fromString(input.get("userId")),
                UUID.fromString(input.get("organizationId")), input.get("role"), input.get("phone"));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
