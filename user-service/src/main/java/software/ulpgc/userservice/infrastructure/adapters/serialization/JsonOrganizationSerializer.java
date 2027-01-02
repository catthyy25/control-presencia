package software.ulpgc.userservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.userservice.architecture.model.Organization;
import software.ulpgc.userservice.architecture.ports.OrganizationSerializer;

public class JsonOrganizationSerializer implements OrganizationSerializer {
    @Override
    public String serialize(Organization organization) {
        return new Gson().toJson(organization);
    }
}
