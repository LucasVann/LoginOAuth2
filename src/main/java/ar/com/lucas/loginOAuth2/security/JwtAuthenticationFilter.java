package ar.com.lucas.loginOAuth2.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.com.lucas.loginOAuth2.service.CustomOAuth2UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final CustomOAuth2UserService customOAuth2UserService;

	public JwtAuthenticationFilter(JwtService jwtService, CustomOAuth2UserService customOAuth2UserService) {
		this.jwtService = jwtService;
		this.customOAuth2UserService = customOAuth2UserService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		// 1️⃣ Si no hay token → seguir
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String jwt = authHeader.substring(7);
		String email = jwtService.extractUsername(jwt);

		System.out.println("JWT: " + jwt);
		System.out.println("Email: " + email);
		System.out.println("Auth antes: " + SecurityContextHolder.getContext().getAuthentication());

		// 2️⃣ Si ya está autenticado → no pisar
		if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

			UserDetails userDetails = customOAuth2UserService.loadUserByUsername(email);

			// 3️⃣ Validar token
			if (jwtService.isTokenValid(jwt, userDetails)) {

				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,
						null, userDetails.getAuthorities());

				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				// 🔥 ESTA LÍNEA ES LA CLAVE DE TODO
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}

		filterChain.doFilter(request, response);
	}
}
