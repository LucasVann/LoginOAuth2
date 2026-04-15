package ar.com.lucas.loginOAuth2.security;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.entities.Roles;
import ar.com.lucas.loginOAuth2.repository.RoleRepository;
import ar.com.lucas.loginOAuth2.repository.UserRepository;
import ar.com.lucas.loginOAuth2.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final JwtService jwtService;
	private final UserService userService;
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;

	@Value("${FRONTEND_URL:http://localhost:5173}")
	private String frontendUrl;

	public OAuth2LoginSuccessHandler(JwtService jwtService, UserService userService, UserRepository userRepository,
			RoleRepository roleRepository) {
		this.jwtService = jwtService;
		this.userService = userService;
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
	}

	private Provider checkProvider(String auth) {
		if ("google".equalsIgnoreCase(auth))
			return Provider.GOOGLE;
		if ("github".equalsIgnoreCase(auth))
			return Provider.GITHUB;
		return Provider.LOCAL;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {

		OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
		String email = oauth2User.getAttribute("email");
		String name = oauth2User.getAttribute("name");
		String providerId = oauth2User.getAttribute("sub");
		Roles adminRole = roleRepository.findByName("ADMIN")
				.orElseThrow(() -> new RuntimeException("Error: El rol ADMIN no existe en la base de datos."));

		// Como es un Set, lo agregamos así:
		Set<Roles> roles = new HashSet<>();
		roles.add(adminRole);


		AppUser user = userRepository.findByEmail(email).orElseGet(() -> {
			AppUser newUser = new AppUser();
			newUser.setUsername(name);
			newUser.setEmail(email);
			newUser.setProvider(Provider.GOOGLE);
			newUser.setProviderId(providerId);
			newUser.setEnabled(true);
			newUser.setAccountNonExpired(true);
			newUser.setAccountNonLocked(true);
			newUser.setCredentialsNonExpired(true);
			newUser.setRoles(roles);
			return userRepository.save(newUser);
		});

		String token = jwtService.generateToken(user);

		// Guardamos el token en una cookie HttpOnly temporal
		// El frontend la lee llamando a GET /auth/token
		Cookie cookie = new Cookie("pending_jwt", token);
		cookie.setHttpOnly(true);
		cookie.setPath("/");
		cookie.setMaxAge(60); // solo dura 60 segundos, alcanza para el handshake
		// cookie.setSecure(true); // descomentar en producción con HTTPS
		response.addCookie(cookie);

		// Redirigimos al frontend sin exponer el token en la URL
		getRedirectStrategy().sendRedirect(request, response,  frontendUrl + "/dashboard?token=" + token);
	}
}
