package ar.com.lucas.loginOAuth2.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import ar.com.lucas.loginOAuth2.security.CustomAuthenticationFailureHandler;
import ar.com.lucas.loginOAuth2.security.OAuth2LoginSuccessHandler;
import ar.com.lucas.loginOAuth2.service.CustomOAuth2UserService;

@Configuration
@EnableWebSecurity // Activa la configuración de Spring Security
public class SecurityConfig {

	// Servicio que procesa los datos que vienen de Google/GitHub
	private final CustomOAuth2UserService customOAuth2UserService;

	// Handler que decide qué hacer cuando el login OAuth2 sale bien
	private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

	// Handler que decide qué hacer cuando el login OAuth2 sale bien
	private final CustomAuthenticationFailureHandler failureHandler;

	@Value("${app.cors.allowed-origins}")
	private String allowedOrigins;

	public SecurityConfig(CustomOAuth2UserService customOAuth2UserService,
			OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler, CustomAuthenticationFailureHandler failureHandler) {
		this.customOAuth2UserService = customOAuth2UserService;
		this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
		this.failureHandler = failureHandler;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				// 1. Activar CORS con la configuración del Bean de arriba
				.cors(Customizer.withDefaults()).authorizeHttpRequests(auth -> auth
						// 2. Permitir explícitamente el registro, login y el token
						.requestMatchers("/auth/**").permitAll().requestMatchers("/login/**", "/oauth2/**").permitAll()
						// 3. Opcional: Permitir peticiones OPTIONS (CORS Preflight) a todo
						.requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll().anyRequest()
						.authenticated())
				.oauth2Login(oauth2 -> oauth2.successHandler(oAuth2LoginSuccessHandler));

		return http.build();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();

		// Convertimos el String separado por comas en una lista real
		// Si estás en local, usará "http://localhost:5173"
		// Si estás en Railway, usará la URL de producción
		List<String> origins = Arrays.stream(allowedOrigins.split(",")).map(String::trim)
				.filter(origin -> !origin.isEmpty()).collect(Collectors.toList());

		configuration.setAllowedOrigins(origins);

		// Métodos permitidos
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

		// IMPORTANTE: Permitir todos los headers para evitar errores de "preflight"
		configuration.setAllowedHeaders(Arrays.asList("*"));

		// Permitir el envío de Cookies y el header de Authorization
		configuration.setAllowCredentials(true);
		configuration.setExposedHeaders(Arrays.asList("Authorization"));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
