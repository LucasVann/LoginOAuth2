package ar.com.lucas.loginOAuth2.controller;

import java.util.Arrays;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.lucas.loginOAuth2.dto.ApiResponse;
import ar.com.lucas.loginOAuth2.dto.LoginRequestDTO;
import ar.com.lucas.loginOAuth2.dto.LoginResponseDTO;
import ar.com.lucas.loginOAuth2.dto.RegisterRequestDto;
import ar.com.lucas.loginOAuth2.security.JwtService;
import ar.com.lucas.loginOAuth2.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth/local")
public class AuthController {

	private final AuthService authService;
	private final JwtService jwtService;

	public AuthController(AuthService authService, JwtService jwtService) {
		this.authService = authService;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponseDTO>> login(@Valid @RequestBody LoginRequestDTO dto,
			HttpServletResponse response) {
		try {
			LoginResponseDTO loginResponse = authService.authenticate(dto);

			Cookie cookie = new Cookie("pending_jwt", loginResponse.token());
			cookie.setHttpOnly(true);
			cookie.setSecure(false); // HTTP = false, HTTPS = true
			cookie.setPath("/");
			cookie.setMaxAge(60);
			response.addCookie(cookie);

			return ApiResponse.ok("Login exitoso, cookie generada", loginResponse);
		} catch (Exception e) {
			return ApiResponse.unauthorized("Usuario o contraseña incorrectos");
		}
	}

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequestDto dto) {
		try {
			authService.registerUser(dto);
			return ApiResponse.created("Usuario registrado correctamente", null);
		} catch (IllegalArgumentException e) {
			return ApiResponse.badRequest(e.getMessage());
		}
	}

	@GetMapping("/token")
	public ResponseEntity<ApiResponse<LoginResponseDTO>> getTokenFromCookie(HttpServletRequest request) {

		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return ApiResponse.unauthorized("No hay sesión OAuth2 activa");
		}

		String pendingToken = Arrays.stream(cookies).filter(c -> c.getName().equals("pending_jwt")).findFirst()
				.map(Cookie::getValue).orElse(null);

		if (pendingToken == null) {
			return ApiResponse.unauthorized("No hay token pendiente");
		}

		// Validamos que el token sea legítimo antes de entregarlo
		if (!jwtService.isTokenValid(pendingToken)) {
			return ApiResponse.unauthorized("Token inválido o expirado");
		}

		String email = jwtService.extractEmail(pendingToken);
		return ApiResponse.ok("Token generado", new LoginResponseDTO(pendingToken, email));
	}

}
