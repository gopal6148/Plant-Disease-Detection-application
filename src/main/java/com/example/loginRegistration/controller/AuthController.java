package com.example.loginRegistration.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.example.loginRegistration.dto.*;
import com.example.loginRegistration.service.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
	private final FarmerService farmers;
	private final AuthService auth;

	public AuthController(FarmerService f, AuthService a) {
		farmers = f;
		auth = a;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r) {
		farmers.register(r);
		return ResponseEntity.accepted().body("OTP sent. Verify your selected contact method.");
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<?> verify(@Valid @RequestBody VerifyOtpRequest r) {
		farmers.verify(r);
		return ResponseEntity.ok("Farmer account verified");
	}

	@PostMapping("/resend-otp")
	public ResponseEntity<?> resend(@RequestParam String identifier) {
		farmers.resend(identifier);
		return ResponseEntity.ok("OTP resent");
	}

	@PostMapping("/login")
	public TokenResponse login(@Valid @RequestBody LoginRequest r) {
		return auth.login(r);
	}

	@PostMapping("/admin/login")
	public TokenResponse adminLogin(@Valid @RequestBody LoginRequest r) {
		return auth.adminLogin(r);
	}

	@PostMapping("/refresh")
	public TokenResponse refresh(@Valid @RequestBody RefreshRequest r) {
		return auth.refresh(r.getRefreshToken());
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@Valid @RequestBody RefreshRequest r) {
		auth.logout(r.getRefreshToken());
		return ResponseEntity.ok("Logged out; refresh token revoked");
	}
}
