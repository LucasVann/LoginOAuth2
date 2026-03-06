package ar.com.lucas.loginOAuth2.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final JwtService jwtService;
	private final UserService userService;

	@Value("${app.frontend-url:http://localhost:5173}")
	private String frontendUrl;

	public OAuth2LoginSuccessHandler(JwtService jwtService, UserService userService) {
		this.jwtService = jwtService;
		this.userService = userService;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
	        Authentication authentication) throws IOException {

	    // 1. Aseguramos que el usuario se cree/recupere de la DB
	    userService.getAppUserFromAuthentication(authentication);

	    // 2. FORZAR el guardado del contexto en la sesión
	    HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();
	    repo.saveContext(SecurityContextHolder.getContext(), request, response);

	    // 3. Redirigir
	    String targetUrl = frontendUrl + "/login-success";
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
