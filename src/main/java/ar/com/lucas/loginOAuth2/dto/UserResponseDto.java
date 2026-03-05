package ar.com.lucas.loginOAuth2.dto;

public record UserResponseDto(
	    Long id,
	    String email,
	    String username,
	    String provider,
	    String firstName,
	    String lastName
	) {}