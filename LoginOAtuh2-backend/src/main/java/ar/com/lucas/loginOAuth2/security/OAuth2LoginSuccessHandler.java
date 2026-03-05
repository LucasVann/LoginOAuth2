package ar.com.lucas.loginOAuth2.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final JwtService jwtService;
	private final UserService userService;

	public OAuth2LoginSuccessHandler(JwtService jwtService, UserService userService) {
		this.jwtService = jwtService;
		this.userService = userService;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {

		// 1. El registro/busqueda ahora lo hace el UserService (¡Separación de
		// responsabilidades!)
		// Este método debería encargarse de crear el AppUser si no existe.
		AppUser user = userService.getAppUserFromAuthentication(authentication);

		// 2. Generamos TU token (el de tu app)
		// Usamos el método que ya recibe Authentication y sabe qué hacer
		String token = jwtService.generateToken(authentication);

		// 3. Redirigimos a Vue pasando el token como parámetro en la URL
		// Vue recibirá esto en /login-success?token=ey...
		String targetUrl = "http://localhost:5173/login-success";

		getRedirectStrategy().sendRedirect(request, response, targetUrl);
	}

	private Provider checkProvider(String auth) {
		if ("google".equalsIgnoreCase(auth))
			return Provider.GOOGLE;
		if ("github".equalsIgnoreCase(auth))
			return Provider.GITHUB;
		return Provider.LOCAL;
	}
}