package com.example.loginRegistration.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	@Value("${jwt.secret}")
	private String secret;
	
	@Value("${jwt.access-expiration-ms}")
	private long expiration;

	private SecretKey key() {
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String createAccessToken(String subject) {
		long now = System.currentTimeMillis();
		return Jwts.builder().setSubject(subject).setIssuedAt(new Date(now)).setExpiration(new Date(now + expiration))
				.signWith(key()).compact();
	}

	public String subject(String token) {
		return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody().getSubject();
	}

	public long expiration() {
		return expiration;
	}
}
