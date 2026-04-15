package ar.com.lucas.loginOAuth2.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration}")
	private long expiration;

	public String generateToken(AppUser user) {
	    Map<String, Object> claims = new HashMap<>();
	    claims.put("userId", user.getId());
	    claims.put("roles", user.getRoles().stream().map(role -> role.getName()).toList());
	    
	    return createToken(claims, user.getEmail());
	}

	public String generateToken(UserDetails userDetails) {
	    Map<String, Object> claims = new HashMap<>();
	    claims.put("roles", userDetails.getAuthorities().stream()
	            .map(auth -> auth.getAuthority()).toList());
	    
	    return createToken(claims, userDetails.getUsername());
	}
	
	public String generateToken(Authentication authentication) {
	    UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
	    Map<String, Object> claims = new HashMap<>();
	    claims.put("roles", userPrincipal.getAuthorities().stream()
	            .map(auth -> auth.getAuthority()).toList());

	    return createToken(claims, userPrincipal.getUsername());
	}
	
	private String createToken(Map<String, Object> claims, String subject) {
	    return Jwts.builder()
	            .claims(claims)
	            .subject(subject)
	            .issuedAt(new Date(System.currentTimeMillis()))
	            .expiration(new Date(System.currentTimeMillis() + expiration))
	            .signWith(getSignInKey())
	            .compact();
	}

	// ========================
	// 📤 Extraer datos
	// ========================

	public String extractEmail(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		return claimsResolver.apply(extractAllClaims(token));
	}

	// ========================
	// ✅ Validación
	// ========================

	public boolean isTokenValid(String token, AppUser user) {
		final String email = extractEmail(token);
		return email.equals(user.getEmail()) && !isTokenExpired(token);
	}

	public boolean isTokenValid(String token) {
		try {
			extractAllClaims(token);
			return !isTokenExpired(token);
		} catch (Exception e) {
			return false;
		}
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	// ========================
	// 🔓 Internos
	// ========================

	private Claims extractAllClaims(String token) {
		return Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
	}

	private SecretKey getSignInKey() {
		return Keys.hmacShaKeyFor(secret.getBytes());
	}
}