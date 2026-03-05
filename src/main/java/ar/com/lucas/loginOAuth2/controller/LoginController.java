package ar.com.lucas.loginOAuth2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import ar.com.lucas.loginOAuth2.repository.UserRepository;


@Controller
public class LoginController {

	private UserRepository userRepository;

	public LoginController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/login") 
	public String login() {
		return "login";
	}

	@GetMapping("/")
	public String home2() {
//		List <User> lista = loginRepository.findAll();
		return "Hola";
	}

	@GetMapping("/continue")
	@ResponseBody
	public String home6(String ocn) {
		return ocn + "Hola";
	}
}