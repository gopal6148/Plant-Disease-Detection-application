package com.example.loginRegistration.service;


import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.loginRegistration.dto.*;
import com.example.loginRegistration.entity.*;
import com.example.loginRegistration.repository.*;

@Service
public class FarmerService implements UserDetailsService {
	private final FarmerRepository farmers;
	private final PasswordEncoder encoder;
	private final EmailService email;
	private final SmsOtpSender sms;
	private final SecureRandom random = new SecureRandom();

	public FarmerService(FarmerRepository f, PasswordEncoder e, EmailService mail, SmsOtpSender s) {
		farmers = f;
		encoder = e;
		email = mail;
		sms = s;
	}

	@Transactional
	public void register(RegisterRequest r) {
		String method = r.getVerificationMethod().trim().toUpperCase();
		if (!method.equals("EMAIL") && !method.equals("MOBILE"))
			throw new IllegalArgumentException("verificationMethod must be EMAIL or MOBILE");
		if (method.equals("EMAIL") && (r.getEmail() == null || r.getEmail().isBlank()))
			throw new IllegalArgumentException("Email is required for EMAIL verification");
		if (method.equals("MOBILE") && (r.getMobileNumber() == null || r.getMobileNumber().isBlank()))
			throw new IllegalArgumentException("Mobile number is required for MOBILE verification");
		if (r.getEmail() != null && !r.getEmail().isBlank() && farmers.existsByEmail(r.getEmail().trim().toLowerCase()))
			throw new IllegalArgumentException("Email already registered");
		if (r.getMobileNumber() != null && !r.getMobileNumber().isBlank()
				&& farmers.existsByMobileNumber(r.getMobileNumber()))
			throw new IllegalArgumentException("Mobile already registered");
		Farmer f = new Farmer();
		f.setFullName(r.getFullName().trim());
		f.setEmail(blankToNull(r.getEmail() == null ? null : r.getEmail().trim().toLowerCase()));
		f.setMobileNumber(blankToNull(r.getMobileNumber()));
		f.setPassword(encoder.encode(r.getPassword()));
		f.setVerifiedVia(method);
		String otp = otp();
		f.setOtpHash(encoder.encode(otp));
		f.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
		f.setOtpAttempts(0);
		FarmerAddress a = new FarmerAddress();
		a.setFarmer(f);
		a.setAddressLine(r.getAddressLine());
		a.setVillage(r.getVillage());
		a.setDistrict(r.getDistrict());
		a.setSubDistrict(r.getSubDistrict());
		a.setState(r.getState());
		a.setPincode(r.getPincode());
		a.setPatta(blankToNull(r.getPatta()));
		f.setAddress(a);
		farmers.save(f);
		if (method.equals("EMAIL"))
			email.sendOtp(f.getEmail(), otp);
		else
			sms.send(f.getMobileNumber(), otp);
	}

	@Transactional(noRollbackFor = IllegalArgumentException.class)
	public void verify(VerifyOtpRequest r) {
		Farmer f = find(r.getIdentifier());
		if (f.isVerified())
			return;
		if (f.getOtpExpiresAt() == null || f.getOtpExpiresAt().isBefore(LocalDateTime.now()))
			throw new IllegalArgumentException("OTP expired");
		if (f.getOtpAttempts() >= 5)
			throw new IllegalArgumentException("OTP attempts exceeded; request a new OTP");
		f.setOtpAttempts(f.getOtpAttempts() + 1);
		if (!encoder.matches(r.getOtp(), f.getOtpHash()))
			throw new IllegalArgumentException("Invalid OTP");
		f.setVerified(true);
		f.setOtpHash(null);
		f.setOtpExpiresAt(null);
	}

	@Transactional
	public void resend(String identifier) {
		Farmer f = find(identifier);
		if (f.isVerified())
			throw new IllegalArgumentException("Account already verified");
		String otp = otp();
		f.setOtpHash(encoder.encode(otp));
		f.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
		f.setOtpAttempts(0);
		if (f.getVerifiedVia().equals("EMAIL"))
			email.sendOtp(f.getEmail(), otp);
		else
			sms.send(f.getMobileNumber(), otp);
	}

	public Farmer find(String id) {
		return farmers.findByEmail(id.toLowerCase()).or(() -> farmers.findByMobileNumber(id))
				.orElseThrow(() -> new UsernameNotFoundException("Farmer not found"));
	}

	@Override
	public UserDetails loadUserByUsername(String id) {
		Farmer f = find(id);
		return org.springframework.security.core.userdetails.User.withUsername(f.getUsername())
				.password(f.getPassword()).authorities(f.getAuthorities()).disabled(!f.isVerified()).build();
	}

	private String otp() {
		return String.format("%06d", random.nextInt(1_000_000));
	}

	private String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s;
	}
}
