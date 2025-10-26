package fr.dawan.projetlibre.services;

import java.time.Instant;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements IAuthService {

	JwtEncoder encoder;

	public AuthService(JwtEncoder encoder) {
		this.encoder = encoder;
	}

	public String authenticate(Authentication auth) {
		Instant now = Instant.now();
		long expiry = 36000L;
		StringBuilder scopeBuilder = new StringBuilder();
		scopeBuilder.append(
				auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(" ")));
		JwtClaimsSet claims = JwtClaimsSet.builder().issuer("self").issuedAt(now).expiresAt(now.plusSeconds(expiry))
				.subject(auth.getName()).claim("scope", scopeBuilder.toString()).build();
		return this.encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}
}