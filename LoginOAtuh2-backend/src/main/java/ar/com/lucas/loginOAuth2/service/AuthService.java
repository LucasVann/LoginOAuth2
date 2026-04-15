package ar.com.lucas.loginOAuth2.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.dto.LoginRequestDTO;
import ar.com.lucas.loginOAuth2.dto.LoginResponseDTO;
import ar.com.lucas.loginOAuth2.dto.RegisterRequestDto;
import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.PersonalData;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.repository.UserRepository;
import ar.com.lucas.loginOAuth2.security.JwtService;
import jakarta.transaction.Transactional;

@Service
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
			AuthenticationManager authenticationManager) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.authenticationManager = authenticationManager;
	}

	@Transactional // Si falla PersonalData, no se crea el AppUser
	public void registerUser(RegisterRequestDto dto) {

		if (userRepository.existsByEmail(dto.email())) {
			throw new RuntimeException("El correo electrónico ya está registrado.");
		}

		// 1. Crear Entidad de Seguridad
		AppUser user = new AppUser();
		user.setUsername(dto.username());
		user.setEmail(dto.email());
		user.setPassword(passwordEncoder.encode(dto.password()));
		user.setProvider(Provider.LOCAL);
		user.setEnabled(true);
		user.setAccountNonExpired(true);
		user.setAccountNonLocked(true);
		user.setCredentialsNonExpired(true);

		// 2. Crear Entidad de Datos Personales
		PersonalData personal = new PersonalData();
		personal.setFirstName(dto.firstName());
		personal.setLastName(dto.lastName());
		personal.setBirthDate(dto.birthDate());

		// 3. Vincular (Relación 1 a 1)
		personal.setAppUser(user);
		user.setPersonalData(personal);

		// 4. Guardar (La cascada en AppUser guardará PersonalData)
		userRepository.save(user);
	}

	   public LoginResponseDTO authenticate(LoginRequestDTO dto) {
	        // 1. Spring Security verifica las credenciales
		   authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(dto.username(), dto.password())
	        );

	        // 2. Buscamos el AppUser completo (interno, no sale del service)
	        AppUser user = userRepository.findByUsername(dto.username())
	                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

	        // 3. Generamos el token (interno, no sale del service)
	        String token = jwtService.generateToken(user);

	        // 4. Devolvemos solo el DTO al controller
	        return new LoginResponseDTO(token, user.getEmail());
	    }
}
