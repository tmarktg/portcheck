package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.LoginRequest;
import dev.marktruong.portcheck.api.dto.LoginResponse;
import dev.marktruong.portcheck.domain.Officer;
import dev.marktruong.portcheck.repository.OfficerRepository;
import dev.marktruong.portcheck.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final OfficerRepository officerRepository;
    private final JwtService jwtService;
    private final long expirationMinutes;

    public AuthController(AuthenticationManager authenticationManager,
                           OfficerRepository officerRepository,
                           JwtService jwtService,
                           @Value("${security.jwt.expiration-minutes}") long expirationMinutes) {
        this.authenticationManager = authenticationManager;
        this.officerRepository = officerRepository;
        this.jwtService = jwtService;
        this.expirationMinutes = expirationMinutes;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        Officer officer = officerRepository.findByUsername(request.username()).orElseThrow();
        String token = jwtService.issue(officer.getUsername(), officer.getRole().name(), officer.getId());
        Instant expiresAt = Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES);
        return new LoginResponse(token, expiresAt, officer.getRole().name());
    }
}
