package org.example.spring_boot_security_jwt_auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.spring_boot_security_jwt_auth.dto.response.UserProfileResponseDto;
import org.example.spring_boot_security_jwt_auth.service.auth.UserService;
import org.example.spring_boot_security_jwt_auth.util.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class ProfileController {

    private final UserService userService;
    private final ApiResponse apiResponse;

    public ProfileController(UserService userService, ApiResponse apiResponse) {
        this.userService = userService;
        this.apiResponse = apiResponse;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(HttpServletRequest request) {
        UserProfileResponseDto responseData = userService.profile(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(apiResponse.success(true, "Operation successful", responseData, null));
    }
}
