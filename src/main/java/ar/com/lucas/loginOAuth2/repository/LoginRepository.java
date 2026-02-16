package ar.com.lucas.loginOAuth2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.com.lucas.loginOAuth2.entities.User;

@Repository
public interface LoginRepository extends JpaRepository<User, Long> {

}