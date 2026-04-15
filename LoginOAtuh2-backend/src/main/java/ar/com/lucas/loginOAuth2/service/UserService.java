package ar.com.lucas.loginOAuth2.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.dto.UserResponseDTO;
import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.repository.UserRepository;
import ar.com.lucas.loginOAuth2.security.JwtService;

@Service
public class UserService {

	private static final Logger log = LoggerFactory.getLogger(UserService.class);

	private final UserRepository userRepository;
	private final JwtService jwtService;

	public UserService(UserRepository userRepository, JwtService jwtService) {
		this.userRepository = userRepository;
		this.jwtService = jwtService;
	}

	public UserResponseDTO getUserInfoFromToken(String authHeader) {
		String email = jwtService.extractEmail(authHeader.replace("Bearer ", ""));
		AppUser user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
		return UserResponseDTO.fromEntity(user);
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

	public AppUser getAppUserFromAuthentication(Authentication authentication) {
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		String email = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");

		// Buscamos al usuario por email
		return userRepository.findByEmail(email).orElseGet(() -> {
			// Si no existe, lo creamos y guardamos en la DB
			AppUser newUser = new AppUser();
			newUser.setEmail(email);
			newUser.setUsername(name != null ? name : email);
			newUser.setProvider(Provider.GOOGLE); // O detectar el provider dinámicamente
			newUser.setEnabled(true);
			// No seteamos password porque es OAuth2
			return userRepository.save(newUser);
		});
	}

	public UserResponseDTO getUserDtoFromAuth(Authentication auth) {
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
		return new UserResponseDTO(user.getId(), user.getEmail(), user.getUsername(), user.getProvider().toString(),
				user.getPersonalData() != null ? user.getPersonalData().getFirstName() : "Sin nombre",
				user.getPersonalData() != null ? user.getPersonalData().getLastName() : "Sin apellido");
	}

}
