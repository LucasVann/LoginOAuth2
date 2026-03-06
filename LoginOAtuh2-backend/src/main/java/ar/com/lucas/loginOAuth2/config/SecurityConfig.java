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

		List<String> origins = Arrays.stream(allowedOrigins.split(",")).map(String::trim)
				.filter(origin -> !origin.isEmpty()).collect(Collectors.toList());

		configuration.setAllowedOrigins(origins);
		configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

		// CAMBIO CLAVE: Permitir todos los headers para evitar el error de "preflight"
		configuration.setAllowedHeaders(Arrays.asList("*"));

		// Opcional: Exponer headers si vas a usar el Token JWT en el header
		configuration.setExposedHeaders(Arrays.asList("Authorization"));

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
