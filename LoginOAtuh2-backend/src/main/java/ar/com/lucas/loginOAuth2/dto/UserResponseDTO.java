package ar.com.lucas.loginOAuth2.dto;

import ar.com.lucas.loginOAuth2.entities.AppUser;

public record UserResponseDTO(Long id, String email, String username, String provider, String firstName,
		String lastName) {

	public static UserResponseDTO fromEntity(AppUser user) {
		return new UserResponseDTO(user.getId(), user.getEmail(), user.getUsername(), user.getProvider().toString(),
				user.getPersonalData() != null ? user.getPersonalData().getFirstName() : "N/A",
				user.getPersonalData() != null ? user.getPersonalData().getLastName() : "N/A");
	}
}