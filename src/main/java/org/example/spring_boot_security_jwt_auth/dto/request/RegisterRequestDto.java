package org.example.spring_boot_security_jwt_auth.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "Name is required!")
    @Size(min=2, message = "Name will be at least 2 character long!")
    @Size(max=50, message = "Name can not exceeded 50 character!")
    @Pattern(regexp = "^[A-Za-z. ]+$", message = "Name will be only character")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long and contain uppercase, lowercase, number, and special character"
    )
    @Size(max=60, message = "Password can not exceeded 60 character long!")
    private String password;
}
