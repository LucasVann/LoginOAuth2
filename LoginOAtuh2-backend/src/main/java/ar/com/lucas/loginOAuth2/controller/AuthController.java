package ar.com.lucas.loginOAuth2.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.lucas.loginOAuth2.dto.ApiResponse;
import ar.com.lucas.loginOAuth2.dto.LoginRequestDto;
import ar.com.lucas.loginOAuth2.dto.RegisterRequestDto;
import ar.com.lucas.loginOAuth2.security.JwtService;
import ar.com.lucas.loginOAuth2.security.OAuth2LoginSuccessHandler;
import ar.com.lucas.loginOAuth2.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;
	private final JwtService jwtService;

	public AuthController(AuthService authService, JwtService jwtService) {
		this.authService = authService;
		this.jwtService = jwtService;
	}

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequestDto dto) {
		authService.registerUser(dto);
		return ResponseEntity.ok(ApiResponse.success("Usuario registrado exitosamente", null));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequestDto dto) {
		// 1. El controlador no valida contraseñas, lo hace el Service
		String token = authService.authenticate(dto);

		// 2. Devolvemos el token en nuestro DTO estándar
		return ResponseEntity.ok(ApiResponse.success("Login exitoso", Map.of("token", token)));
	}

	@GetMapping("/token")
	public ResponseEntity<?> getToken(Authentication authentication) {
		// Si authentication es null, la sesión no se mantuvo
		if (authentication == null || !authentication.isAuthenticated()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("No autenticado", false, null));
		}

		String token = jwtService.generateToken(authentication);
		Map<String, String> data = new HashMap<>();
		data.put("token", token);

		return ResponseEntity.ok(new ApiResponse("Token generado", true, data));
	}
}
