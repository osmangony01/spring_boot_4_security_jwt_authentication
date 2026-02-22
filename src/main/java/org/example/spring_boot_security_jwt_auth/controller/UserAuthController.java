package org.example.spring_boot_security_jwt_auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.spring_boot_security_jwt_auth.dto.request.AuthenticationRequestDto;
import org.example.spring_boot_security_jwt_auth.dto.request.RegisterRequestDto;
import org.example.spring_boot_security_jwt_auth.dto.response.AuthenticationResponseDto;
import org.example.spring_boot_security_jwt_auth.dto.response.RefreshTokenResponseDto;
import org.example.spring_boot_security_jwt_auth.dto.response.RegisterResponseDto;
import org.example.spring_boot_security_jwt_auth.service.auth.UserService;
import org.example.spring_boot_security_jwt_auth.util.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class UserAuthController {

    private final UserService userService;
    private final ApiResponse apiResponse;

    public UserAuthController(UserService userService, ApiResponse apiResponse) {
        this.userService = userService;
        this.apiResponse = apiResponse;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDto dto) {
        RegisterResponseDto createdUser = userService.addUser(dto);
        // wrap the ApiResponse Map into a ResponseEntity so the controller returns a valid ResponseEntity
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apiResponse.success(true, "Operation successful", createdUser, null));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthenticationRequestDto dto) {
        AuthenticationResponseDto responseData = userService.authenticate(dto);

        return ResponseEntity.status(HttpStatus.OK)
                .body(apiResponse.success(true, "Operation successful", responseData, null));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response){
        RefreshTokenResponseDto tokens = userService.refreshToken(request, response);

        return ResponseEntity.status(HttpStatus.OK)
                .body(apiResponse.success(true, "Operation successful", tokens, null));
    }


}
