package ar.com.lucas.loginOAuth2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.entities.Roles;

@Repository
public interface RoleRepository extends JpaRepository<Roles, Long> {
	
	Optional<Roles> findByName(String name);
	 
}