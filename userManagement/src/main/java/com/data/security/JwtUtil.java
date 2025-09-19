package com.data.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.*;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtil {
	private final Key key;
	private final long jwtExpirationMs;

	public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long jwtExpirationMs) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.jwtExpirationMs = jwtExpirationMs;
	}

	public String generateToken(org.springframework.security.core.userdetails.UserDetails userDetails) {
		Map<String, Object> claims = new HashMap<>();
		var roles = userDetails.getAuthorities().stream().map(Object::toString).collect(Collectors.toList());
		claims.put("roles", roles);

		return Jwts.builder().setSubject(userDetails.getUsername()).addClaims(claims).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs)).signWith(key).compact();
	} 

	public String getUsernameFromToken(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
			return true;
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}

}
