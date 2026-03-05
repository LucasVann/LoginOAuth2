package ar.com.lucas.loginOAuth2.config;

import java.util.Arrays;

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

	public SecurityConfig(CustomOAuth2UserService customOAuth2UserService,
			OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler, CustomAuthenticationFailureHandler failureHandler) {
		this.customOAuth2UserService = customOAuth2UserService;
		this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
		this.failureHandler = failureHandler;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()) // Recordá deshabilitar CSRF para APIs
				.cors(Customizer.withDefaults()) // Activamos CORS
				.authorizeHttpRequests(auth -> auth
						// REGLA DE ORO: Tus endpoints de registro y login MANUAL deben ser públicos
						.requestMatchers("/auth/**").permitAll().requestMatchers("/login/**", "/oauth2/**").permitAll()

						// El resto requiere autenticación
						.anyRequest().authenticated())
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
		// 1. IMPORTANTE: El origen debe ser exacto (no puedes usar "*" si permites
		// credenciales)
		configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
		// 2. Permitir los métodos que usas
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		// 3. Permitir los headers necesarios
		configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
		// 4. LA CLAVE: Permitir el envío de cookies/credenciales
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}