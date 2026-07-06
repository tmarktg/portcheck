package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.domain.Officer;
import dev.marktruong.portcheck.domain.OfficerRole;
import dev.marktruong.portcheck.repository.OfficerRepository;
import dev.marktruong.portcheck.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private OfficerRepository officerRepository;

    @MockBean
    private JwtService jwtService;

    @Test
    void validLoginReturnsToken() throws Exception {
        Officer officer = new Officer("jsmith", "hash", OfficerRole.OFFICER);
        when(officerRepository.findByUsername("jsmith")).thenReturn(Optional.of(officer));
        when(jwtService.issue("jsmith", "OFFICER", null)).thenReturn("fake-jwt-token");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"jsmith","password":"portcheck-demo-2026"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.role").value("OFFICER"));
    }

    @Test
    void invalidCredentialsReturn401ProblemDetail() throws Exception {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad creds"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"jsmith","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
}
