package ar.com.lucas.loginOAuth2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Provider;

@Repository
public interface UserRepository extends JpaRepository<AppUser, Long> {
	
	 Optional<AppUser> findByEmail(String email);
	 
	 Optional<AppUser> findByUsername(String userName);

	 Optional<AppUser> findByProviderAndProviderId(Provider google, String providerId);
	 
	 boolean existsByEmail(String email);
	 
}