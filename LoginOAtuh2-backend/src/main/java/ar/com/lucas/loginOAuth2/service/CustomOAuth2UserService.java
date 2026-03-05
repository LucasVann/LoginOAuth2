package ar.com.lucas.loginOAuth2.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.entities.Provider;
import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.repository.UserRepository;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	private final UserRepository userRepository;

	public CustomOAuth2UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

		OAuth2User oAuth2User = super.loadUser(userRequest);

		String email = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");

		// Buscar usuario en DB
		AppUser user = userRepository.findByEmail(email).orElseGet(() -> {
			AppUser newUser = new AppUser();
			newUser.setEmail(email);
			newUser.setUsername(name);
			newUser.setProvider(Provider.GOOGLE);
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