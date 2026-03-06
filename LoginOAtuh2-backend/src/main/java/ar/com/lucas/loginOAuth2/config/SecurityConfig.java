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
import org.springframework.security.config.http.SessionCreationPolicy;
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
		http.csrf(csrf -> csrf.disable()).cors(Customizer.withDefaults()).sessionManagement(session -> session
				// Aseguramos que Spring use sesiones de Servlet
				.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
				.authorizeHttpRequests(auth -> auth.requestMatchers("/auth/**", "/login/**", "/oauth2/**").permitAll()
						.anyRequest().authenticated())
				.oauth2Login(oauth -> oauth.successHandler(oAuth2LoginSuccessHandler));

		return http.build();
	}

	// Verifica que tu Bean de CORS permita explícitamente las credenciales
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		// Usa la lista de tus dominios de Railway sin el "/" al final
		configuration.setAllowedOrigins(Arrays.asList("https://loginoauth2-frontend-production.up.railway.app"));
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(Arrays.asList("*"));
		configuration.setAllowCredentials(true); // <--- ESTO ES VITAL

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
