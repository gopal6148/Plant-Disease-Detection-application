package com.example.loginRegistration.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.loginRegistration.dto.*;
import com.example.loginRegistration.entity.*;
import com.example.loginRegistration.repository.*;
import com.example.loginRegistration.security.JwtService;

@Service
public class AuthService {
	private final FarmerService farmers;
	private final FarmerRepository farmerRepo;
	private final RefreshTokenRepository tokens;
	private final PasswordEncoder encoder;
	private final JwtService jwt;
	private final SecureRandom random = new SecureRandom();

	@Value("${jwt.refresh-expiration-days}")
	private long refreshDays;

	public AuthService(FarmerService f, FarmerRepository fr, RefreshTokenRepository tr, PasswordEncoder e,
			JwtService j) {
		farmers = f;
		farmerRepo = fr;
		tokens = tr;
		encoder = e;
		jwt = j;
	}

	@Transactional
	public TokenResponse login(LoginRequest r) {
		Farmer f = farmers.find(r.getIdentifier());
		if (!"FARMER".equals(f.getRole()))
			throw new IllegalArgumentException("Use the admin login endpoint");
		return authenticate(f, r.getPassword());
	}

	@Transactional
	public TokenResponse adminLogin(LoginRequest r) {
		Farmer f = farmers.find(r.getIdentifier());
		if (!"ADMIN".equals(f.getRole()))
			throw new IllegalArgumentException("Admin account not found");
		return authenticate(f, r.getPassword());
	}

	private TokenResponse authenticate(Farmer f, String password) {
		if (!f.isVerified())
			throw new IllegalArgumentException("Verify email/mobile before login");
		if (!encoder.matches(password, f.getPassword()))
			throw new IllegalArgumentException("Invalid credentials");
		return issue(f);
	}

	@Transactional(noRollbackFor = IllegalArgumentException.class)
	public TokenResponse refresh(String raw) {
		RefreshToken old = tokens.findByTokenHashAndRevokedFalse(hash(raw))
				.orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
		if (old.getExpiresAt().isBefore(LocalDateTime.now())) {
			old.setRevoked(true);
			throw new IllegalArgumentException("Refresh token expired");
		}
		old.setRevoked(true);
		return issue(old.getFarmer());
	}

	@Transactional
	public void logout(String raw) {
		tokens.findByTokenHashAndRevokedFalse(hash(raw)).ifPresent(t -> t.setRevoked(true));
	}

	private TokenResponse issue(Farmer f) {
		byte[] b = new byte[48];
		random.nextBytes(b);
		String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
		RefreshToken t = new RefreshToken();
		t.setFarmer(f);
		t.setTokenHash(hash(refresh));
		t.setExpiresAt(LocalDateTime.now().plusDays(refreshDays));
		tokens.save(t);
		return new TokenResponse(jwt.createAccessToken(f.getUsername()), refresh, "Bearer", jwt.expiration() / 1000);
	}

	private String hash(String value) {
		try {
			return java.util.HexFormat.of()
					.formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
