package com.tawhid.taskpilotai.auth.service;

import com.tawhid.taskpilotai.auth.dto.AuthRequest;
import com.tawhid.taskpilotai.auth.dto.AuthResponse;
import com.tawhid.taskpilotai.auth.dto.RegisterRequest;
import com.tawhid.taskpilotai.auth.dto.RegisterResponse;
import com.tawhid.taskpilotai.auth.entity.Role;
import com.tawhid.taskpilotai.auth.entity.User;
import com.tawhid.taskpilotai.auth.repository.UserRepository;
import com.tawhid.taskpilotai.auth.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public RegisterResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("Username is already in use");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRoles(Set.of(Role.ROLE_USER));
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        User saved = userRepository.save(user);

        return new RegisterResponse(
                saved.getId(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getRoles(),
                saved.getCreatedAt()
        );
    }

    public AuthResponse login(AuthRequest req) {
        try {
            var token = new UsernamePasswordAuthenticationToken(req.username(), req.password());
            authenticationManager.authenticate(token);

            String jwt = jwtUtil.generateToken(req.username());
            return new AuthResponse(jwt, "Bearer");
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Invalid credentials");
        }
    }
}
