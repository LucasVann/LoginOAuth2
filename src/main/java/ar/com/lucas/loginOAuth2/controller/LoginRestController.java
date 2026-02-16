package ar.com.lucas.loginOAuth2.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.com.lucas.loginOAuth2.entities.User;

@RestController
public class LoginRestController {

	@GetMapping("/home")
	public String home2() {
//		List <User> lista = loginRepository.findAll();
		return "Hola";
	}
}
