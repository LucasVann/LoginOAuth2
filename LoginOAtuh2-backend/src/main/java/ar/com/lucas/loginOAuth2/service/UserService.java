package ar.com.lucas.loginOAuth2.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.dto.UserResponseDto;
import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.repository.UserRepository;

@Service
public class UserService {

	private static final Logger log = LoggerFactory.getLogger(UserService.class);
	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public AppUser findUserByAuthentication(Authentication authentication) {
		String email;
		Object principal = authentication.getPrincipal();

		if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User oAuth2User) {
			email = oAuth2User.getAttribute("email");
			if (email == null)
				email = oAuth2User.getAttribute("login"); // Caso GitHub
		} else {
			email = authentication.getName();
		}

		return userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado en la base de datos"));
	}

	public AppUser getAppUserFromAuthentication(Authentication auth) {
		if (auth == null)
			throw new RuntimeException("No autenticado");

		String email;
		Object principal = auth.getPrincipal();

		if (principal instanceof OAuth2User oauth2) {
			email = oauth2.getAttribute("email");
			if (email == null)
				email = oauth2.getAttribute("login"); // Caso GitHub
		} else if (principal instanceof UserDetails userDetails) {
			email = userDetails.getUsername();
		} else {
			throw new RuntimeException("Tipo de autenticación no soportada");
		}

		return userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado en la base de datos"));
	}

	public UserResponseDto getUserDtoFromAuth(Authentication auth) {
		// 1. Validamos que la autenticación no sea nula (Regla de seguridad)
		if (auth == null || !auth.isAuthenticated()) {
			log.warn("Intento de acceso a /me sin autenticación válida");
			throw new RuntimeException("No hay una sesión activa o el token es inválido");
		}

		// 2. Buscamos al usuario en la base de datos (Capa Service)
		// Usamos el método que ya definimos para extraer el email según el tipo de
		// login
		AppUser user = getAppUserFromAuthentication(auth);

		log.debug("Mapeando datos para el usuario: {}", user.getEmail());

		// 3. Mapeamos a DTO (Información no sensible)
		// Aquí decidimos exactamente qué ve el frontend y qué no
		return new UserResponseDto(user.getId(), user.getEmail(), user.getUsername(), user.getProvider().toString(),
				user.getPersonalData() != null ? user.getPersonalData().getFirstName() : "Sin nombre",
				user.getPersonalData() != null ? user.getPersonalData().getLastName() : "Sin apellido");
	}
}