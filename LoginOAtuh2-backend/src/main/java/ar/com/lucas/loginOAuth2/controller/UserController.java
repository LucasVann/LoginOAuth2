package ar.com.lucas.loginOAuth2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.lucas.loginOAuth2.dto.ApiResponse;
import ar.com.lucas.loginOAuth2.dto.UserResponseDTO;
import ar.com.lucas.loginOAuth2.repository.UserRepository;
import ar.com.lucas.loginOAuth2.security.JwtService;
import ar.com.lucas.loginOAuth2.service.UserService;

@RestController
@RequestMapping("/api/user/")
public class UserController {

	private final UserService userService;
	private final JwtService jwtService;

	public UserController(UserService userService, JwtService jwtService, UserRepository userRepository) {
		this.userService = userService;
		this.jwtService = jwtService;
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDTO>> me(@RequestHeader("Authorization") String authHeader) {
		UserResponseDTO dto = userService.getUserInfoFromToken(authHeader);
		return ApiResponse.ok("Usuario obtenido", dto);
	}
}