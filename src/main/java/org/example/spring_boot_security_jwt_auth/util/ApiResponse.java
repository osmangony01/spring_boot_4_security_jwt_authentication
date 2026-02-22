package org.example.spring_boot_security_jwt_auth.util;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ApiResponse {

    public Map<String, Object> resFormat(boolean success, String message, Object data, Object error) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", message);
        response.put("data", data);
        response.put("error", error);

        return response;
    }

    public Map<String, Object> success(boolean success, String message, Object data, Object error) {
        return resFormat(success, message, data, error);
    }

    public Map<String, Object> error(boolean success, String message, Object data, Object error) {
        return resFormat(success, message, data, error);
    }
}
