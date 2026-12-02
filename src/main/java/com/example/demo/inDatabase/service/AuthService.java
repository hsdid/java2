package com.example.demo.inDatabase.service;

import com.example.demo.inDatabase.exception.UserAlreadyExists;
import com.example.demo.inDatabase.model.User;
import com.example.demo.inDatabase.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final long expirationMinutes;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authManager,
            @Value("${jwt.expiration-minutes}")
            long expirationMinutes,
            JwtEncoder jwtEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.expirationMinutes = expirationMinutes;
        this.jwtEncoder = jwtEncoder;
    }

    public UUID register(String email, String password) {
        validate(email, password);

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExists("User with this email already exists");
        }

        User user = userRepository.save(new User(UUID.randomUUID(), email, passwordEncoder.encode(password)));

        return user.getId();
    }

    public String authenticate(String email, String password) {
        validate(email, password);
        Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("demo")
                .subject(auth.getName())
                .issuedAt(now)
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES))
                .claim("roles", auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
                ).build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private void validate(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Email and password cannot be blank");
        }
    }
}
