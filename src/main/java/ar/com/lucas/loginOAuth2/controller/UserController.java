package ar.com.lucas.loginOAuth2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.lucas.loginOAuth2.dto.ApiResponse;
import ar.com.lucas.loginOAuth2.dto.UserResponseDto;
import ar.com.lucas.loginOAuth2.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDto>> getMe(Authentication auth) {
		UserResponseDto data = userService.getUserDtoFromAuth(auth);
		return ResponseEntity.ok(ApiResponse.success("Datos recuperados", data));
	}
}