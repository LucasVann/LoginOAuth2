package ar.com.lucas.loginOAuth2.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import ar.com.lucas.loginOAuth2.entities.User;
import ar.com.lucas.loginOAuth2.repository.LoginRepository;

@Controller
public class LoginController {

	private LoginRepository loginRepository;

	public LoginController(LoginRepository loginRepository) {
		this.loginRepository = loginRepository;
	}
	
    @GetMapping("/login")
    public String login() {
        return "login"; // ⚠ SIN .html
    }

	@GetMapping("/")
	public String home2() {
		List <User> lista = loginRepository.findAll();
		return "Hola";
	}

	@GetMapping("/continue")
	@ResponseBody
	public String home6(String ocn) {
		return ocn + "Hola";
	}
}