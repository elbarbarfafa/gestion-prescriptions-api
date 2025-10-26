package fr.dawan.projetlibre.services;

import org.springframework.security.core.Authentication;

public interface IAuthService {

	/**
	 * Crée un token JWT basé sur l'authentication avec sa durée et les rôles
	 * 
	 * @param auth
	 * @return la valeur du token JWT.
	 */
	public String authenticate(Authentication auth);
	
}
