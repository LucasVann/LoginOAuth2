package ar.com.lucas.loginOAuth2.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import ar.com.lucas.loginOAuth2.entities.AppUser;
import ar.com.lucas.loginOAuth2.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final UserService userService;

	public JwtService(UserService userService) {
		this.userService = userService;
	}

	// ⚠️ mínimo 256 bits para HS256
	private static final String SECRET_KEY = "MI_CLAVE_SECRETA_SUPER_LARGA_DE_AL_MENOS_32_CARACTERES";

	private static final long EXPIRATION_MS = 1000 * 60 * 60 * 24; // 24h

	// ========================
	// 🔑 Generar token
	// ========================

	public String generateToken(Authentication auth) {
		// Delegamos al UserService la obtención del usuario real
		AppUser user = userService.getAppUserFromAuthentication(auth);

		// Ahora generamos el token con los datos del AppUser (id, email, roles, etc.)
		return buildToken(user);
	}
	
	// Este método acepta directamente tu entidad AppUser
	public String generateToken(AppUser user) {
	    Map<String, Object> extraClaims = new HashMap<>();
	    extraClaims.put("userId", user.getId());
	    extraClaims.put("role", user.getRoles()); // O la lógica de roles que tengas

	    return Jwts.builder()
	            .setClaims(extraClaims)
	            .setSubject(user.getEmail()) // Usamos el email como identificador
	            .setIssuedAt(new Date(System.currentTimeMillis()))
	            .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
	            .signWith(getSignInKey(), SignatureAlgorithm.HS256)
	            .compact();
	}

	private String buildToken(AppUser user) {
		Map<String, Object> extraClaims = new HashMap<>();
		extraClaims.put("userId", user.getId());
		extraClaims.put("provider", user.getProvider().toString());

		return Jwts.builder().setClaims(extraClaims).setSubject(user.getEmail())
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS)) // 24hs
				.signWith(getSignInKey(), SignatureAlgorithm.HS256) // <--- ESTO ES VITAL
				.compact();
	}

	// ========================
	// 📤 Extraer datos
	// ========================
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	// ========================
	// ✅ Validación
	// ========================
	public boolean isTokenValid(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	// ========================
	// 🔓 Internos
	// ========================
	// En tu JwtService.java
	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSignInKey()) // <--- ASEGURATE DE QUE ESTA KEY SEA LA MISMA
				.build().parseClaimsJws(token) // Aquí es donde da el error si no está firmado
				.getBody();
	}

	private Key getSignInKey() {
		return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
	}
}
