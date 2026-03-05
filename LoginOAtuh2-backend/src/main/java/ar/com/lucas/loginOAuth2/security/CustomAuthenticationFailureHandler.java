package ar.com.lucas.loginOAuth2.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {

		// 🔥 Acá decidís qué hacer cuando el login falla

		System.out.println("Login falló: " + exception.getMessage());

		// Ejemplo 1: redirigir
		response.sendRedirect("/login?error=true");

		// Ejemplo 2 (API REST):
		// response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		// response.getWriter().write("Credenciales incorrectas");
	}
}