package ar.com.lucas.loginOAuth2.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

//	@Bean
//	public DefaultSecurityFilterChain scurityFilterChain(HttpSecurity http) throws Exception {
//
//		// Aca le estoy diciendo que todas las request tiene que ser autenticadas
//		http.authorizeHttpRequests(
//				auth -> auth.anyRequest().authenticated());
//
//		// Aca le estoy diciendo que si se tiene que autenticar los puede hacer com
//		// 'withDefaults' (google/github) tengo que agregar las properties
//		http.oauth2Login(Customizer.withDefaults());
//
//		// Aca le indico a donde va a ir despues de hacer el login succesful
//		http.oauth2Login(oauth -> oauth.defaultSuccessUrl("/", true));
//
//		return http.build();
//	}
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

	    http
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/login").permitAll()
	            .anyRequest().authenticated()
	        )
	        .formLogin(form -> form
	            .loginPage("/login")
	            .defaultSuccessUrl("/home", true)
	            .permitAll()
	        )
	        .oauth2Login(oauth -> oauth
	            .loginPage("/login")
	            .defaultSuccessUrl("/home", true)
	        );

	    return http.build();
	}


}
