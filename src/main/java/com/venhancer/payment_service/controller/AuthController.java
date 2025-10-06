package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.LoginRequestDTO;
import com.venhancer.payment_service.entity.User;
import com.venhancer.payment_service.exception.CustomAuthException;
import com.venhancer.payment_service.repository.UserRepository;
import com.venhancer.payment_service.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    private static final String PHONE_REGEX = "^\\d{11}$";

    private static String trimOrNull(String s) {
        return s == null ? null : s.trim();
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody LoginRequestDTO request) {
        String phone = trimOrNull(request.getPhoneNumber());
        String password = trimOrNull(request.getPassword());

        if (phone == null || phone.isBlank() || password == null || password.isBlank()) {
            throw new CustomAuthException("Phone number and password are required");
        }

        if (!phone.matches(PHONE_REGEX)) {
            throw new CustomAuthException("Phone number must be exactly 11 digits (0-9) with no spaces or symbols");
        }

        if (userRepository.findByPhoneNumber(phone).isPresent()) {
            throw new CustomAuthException("A user with this phone number already exists");
        }

        User newUser = new User();
        newUser.setPhoneNumber(phone);
        newUser.setPassword(passwordEncoder.encode(password));
        userRepository.save(newUser);

        return ResponseEntity.ok(Map.of("message", "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        String phone = trimOrNull(request.getPhoneNumber());
        String password = trimOrNull(request.getPassword());

        if (phone == null || phone.isBlank() || password == null || password.isBlank()) {
            throw new CustomAuthException("Phone number and password are required");
        }

        if (!phone.matches(PHONE_REGEX)) {
            throw new CustomAuthException("Phone number must be exactly 11 digits (0-9) with no spaces or symbols");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(phone, password)
            );

            var foundUser = userRepository.findByPhoneNumber(phone)
                    .orElseThrow(() -> new CustomAuthException("User not found"));

            var jwtToken = jwtService.generateToken(foundUser);
            return ResponseEntity.ok(Map.of("token", jwtToken));

        } catch (BadCredentialsException ex) {

            throw new BadCredentialsException("Invalid phone number or password");
        }
    }
}
