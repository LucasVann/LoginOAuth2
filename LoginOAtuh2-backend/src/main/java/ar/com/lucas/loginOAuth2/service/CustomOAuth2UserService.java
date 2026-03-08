package ar.com.lucas.loginOAuth2.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.repository.UserRepository;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	private final UserRepository userRepository;
	private final String email;

	public CustomOAuth2UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
		this.email = "";
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

		OAuth2User oAuth2User = super.loadUser(userRequest);

		String registrationId = userRequest.getClientRegistration().getRegistrationId();
		Provider provider;
		String tempEmail = "";
		String tempname = "";

		if ("github".equalsIgnoreCase(registrationId)) {
			tempEmail = oAuth2User.getAttribute("email");
			if (tempEmail == null) {
				// A veces GitHub no devuelve el email en el mapa principal,
				// habría que pedirlo con una llamada extra o usar el login como fallback
				tempEmail = oAuth2User.getAttribute("login") + "@github.com";
			}
			tempname = oAuth2User.getAttribute("login");
			provider = Provider.GITHUB;
		} else {
			// Lógica de Google
			tempEmail = oAuth2User.getAttribute("email");
			tempname = oAuth2User.getAttribute("name");
			provider = Provider.GOOGLE;
		}

		final String finalName = tempname;
		final String finalEmail = tempEmail; // Esta es la que usas dentro de la Lambda
		userRepository.findByEmail(finalEmail).orElseGet(() -> {
			AppUser newUser = new AppUser();
			newUser.setEmail(finalEmail);
			newUser.setUsername(finalName);
			newUser.setProvider(provider);
			return userRepository.save(newUser);
		});

		return oAuth2User;
	}

	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		AppUser user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password("") // OAuth2
																												// no
																												// usa
																												// password
				.authorities("ROLE_USER").build();
	}
}