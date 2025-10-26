package fr.dawan.projetlibre.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.dawan.projetlibre.services.IAuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	IAuthService authservice;

	public AuthController(IAuthService authservice) {
		this.authservice = authservice;
	}

	/**
	 * Cette route permet d'identifier un utilisateur et de servir un token
	 * 
	 * @param authentication
	 * @return
	 */
	@PostMapping(path = "/token")
	public ResponseEntity<String> authenticate(Authentication authentication) {
        String token = authservice.authenticate(authentication);
        return ResponseEntity.ok(token);
	}

}