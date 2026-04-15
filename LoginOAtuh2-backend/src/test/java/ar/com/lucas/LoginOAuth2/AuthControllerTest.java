package ar.com.lucas.LoginOAuth2;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.repository.UserRepository;
import ar.com.lucas.loginOAuth2.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean AuthenticationManager authenticationManager;
    @MockBean UserRepository userRepository;
    @MockBean PasswordEncoder passwordEncoder;
    @MockBean JwtService jwtTokenProvider;

    private AppUser mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new AppUser();
        mockUser.setId(1L);
        mockUser.setEmail("user@example.com");
        mockUser.setUsername("testuser");
        mockUser.setPassword("encodedPass");
        mockUser.setProvider(Provider.LOCAL);
        mockUser.setEnabled(true);
        mockUser.setAccountNonExpired(true);
        mockUser.setAccountNonLocked(true);
        mockUser.setCredentialsNonExpired(true);
        mockUser.setRoles(Collections.emptySet());
    }


    @Test
    void login_validCredentials_shouldReturn200WithToken() throws Exception {
        // 1. Crear el objeto de autenticación que queremos que el Mock devuelva
        Authentication authResponse = new UsernamePasswordAuthenticationToken(
                mockUser, null, mockUser.getAuthorities());

        // 2. Configurar los Mocks con 'any()' genérico de Authentication.class
        // Importante: Usa 'any(Authentication.class)' para que Mockito no se confunda
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authResponse);

        when(jwtTokenProvider.generateToken(any(Authentication.class)))
                .thenReturn("jwt.token.value");

        // 3. Ejecutar la petición
        mockMvc.perform(post("/api/auth/local/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "user@example.com", "password", "password123"))))
                .andDo(print()) // Esto te mostrará el flujo en consola
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value("jwt.token.value"));
    }

    @Test
    void register_newUser_shouldReturn201() throws Exception {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPass");
        when(userRepository.save(any(AppUser.class))).thenReturn(mockUser);

        mockMvc.perform(post("/api/auth/local/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("firstName", "new@example.com",
                                        "lastName", "newuser",
                                        "birthDate", LocalDate.parse("2001-12-03"),
                                        "email", "new@example.com",
                                        "username", "newuser",
                                        "password", "password123"))))
                .andExpect(status().isCreated());
    }

}
