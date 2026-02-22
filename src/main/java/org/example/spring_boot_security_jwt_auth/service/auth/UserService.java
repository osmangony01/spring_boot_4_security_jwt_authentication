package org.example.spring_boot_security_jwt_auth.service.auth;

import ch.qos.logback.classic.spi.IThrowableProxy;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.spring_boot_security_jwt_auth.dto.response.UserProfileResponseDto;
import org.example.spring_boot_security_jwt_auth.exception.UserAlreadyExistException;
import org.example.spring_boot_security_jwt_auth.dto.request.AuthenticationRequestDto;
import org.example.spring_boot_security_jwt_auth.dto.request.RegisterRequestDto;
import org.example.spring_boot_security_jwt_auth.dto.response.AuthenticationResponseDto;
import org.example.spring_boot_security_jwt_auth.dto.response.RefreshTokenResponseDto;
import org.example.spring_boot_security_jwt_auth.dto.response.RegisterResponseDto;
import org.example.spring_boot_security_jwt_auth.exception.UserAlreadyExistException;
import org.example.spring_boot_security_jwt_auth.model.User;
import org.example.spring_boot_security_jwt_auth.repository.UserRepository;
import org.example.spring_boot_security_jwt_auth.service.auth.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // Create user
    public RegisterResponseDto addUser(RegisterRequestDto registerRequestDto) {

        // check email exit or not?
        Optional<User> existUser = userRepository.findByEmail(registerRequestDto.getEmail());
        if (existUser.isPresent()) {
            throw new UserAlreadyExistException("Invalid token");
        }

        User user = mapToEntity(registerRequestDto);
        // 🔐 Encode password BEFORE saving
        user.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        User savedUser = userRepository.save(user);

        return mapToDTO(savedUser);
    }


    public AuthenticationResponseDto authenticate(AuthenticationRequestDto authenticationRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authenticationRequestDto.getEmail(),
                        authenticationRequestDto.getPassword()
                )
        );

        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException("Invalid credentials");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        return AuthenticationMapToDTO(user, accessToken, refreshToken);
    }


    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        String authHeader = request.getHeader("Authorization");

        if ((authHeader == null) && !authHeader.startsWith("Bearer ")){
            throw new BadCredentialsException("Invalid token");
        }

        String refreshToken = authHeader.substring(7);
        String email = jwtService.extractUsername(refreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        jwtService.invalidateRefreshToken(user, refreshToken);

        // Clear refresh token cookie
        /*
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
         */

        return ResponseEntity.ok("Logged out successfully");
    }

    public UserProfileResponseDto profile(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if ((authHeader == null) && !authHeader.startsWith("Bearer ")){
            throw new BadCredentialsException("Invalid token");
        }

        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return mapToProfileDTO(user);
    }

    public RefreshTokenResponseDto refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String authHeader = request.getHeader("Authorization");

        if ((authHeader == null) && !authHeader.startsWith("Bearer ")){
            throw new BadCredentialsException("Invalid token");
        }

        String refreshToken = authHeader.substring(7);
        String email = jwtService.extractUsername(refreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if(jwtService.isValidRefreshToken(user, refreshToken)){
            String accessToken = jwtService.generateAccessToken(user.getEmail());

            // Store refresh token in cookie
            /*
            Cookie cookie = new Cookie("refreshToken", newRefreshToken);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(7 * 24 * 60 * 60);
            response.addCookie(cookie);
            */

            return new RefreshTokenResponseDto(accessToken, refreshToken);
        }else{
            throw new BadCredentialsException("Invalid refresh token");
        }
    }

    // Mapping methods
    private RegisterResponseDto mapToDTO(User user) {
        return new RegisterResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserProfileResponseDto mapToProfileDTO(User user) {
        return new UserProfileResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private User mapToEntity(RegisterRequestDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        return user;
    }

    private AuthenticationResponseDto AuthenticationMapToDTO(User user, String accessToken, String refreshToken) {
        return new AuthenticationResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                accessToken,
                refreshToken
        );
    }
}
