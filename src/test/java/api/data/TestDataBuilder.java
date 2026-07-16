package api.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TestDataBuilder {

    public static String generateUniqueEmail() {
        return "automation.test_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }

    public static Map<String, Object> createEmployeePayload(String uniqueEmail, String firstName, String lastName) {
        Map<String, Object> address = new HashMap<>();
        address.put("street", "123 Test Lane");
        address.put("town", "London");
        address.put("postCode", "EC1A 1BB");

        Map<String, Object> contactInfo = new HashMap<>();
        contactInfo.put("email", uniqueEmail);
        contactInfo.put("phone", "+44123456789");
        contactInfo.put("address", address);

        Map<String, Object> payload = new HashMap<>();
        payload.put("firstName", firstName);
        payload.put("lastName", lastName);
        payload.put("dateOfBirth", "1990-01-01");
        payload.put("contactInfo", contactInfo);

        return payload;
    }
}
