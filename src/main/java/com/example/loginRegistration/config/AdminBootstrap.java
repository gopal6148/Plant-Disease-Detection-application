package com.example.loginRegistration.config;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import com.example.loginRegistration.entity.Farmer;
import com.example.loginRegistration.repository.FarmerRepository;

@Configuration
public class AdminBootstrap {
	@Bean
	CommandLineRunner createInitialAdmin(FarmerRepository farmers, PasswordEncoder encoder,
			@Value("${app.admin.email}") String email, @Value("${app.admin.password}") String password,
			@Value("${app.admin.full-name}") String fullName) {
		return args -> {
			// Bootstrap is opt-in: no default or hard-coded admin credentials.
			if (!StringUtils.hasText(email) || !StringUtils.hasText(password))
				return;
			String normalizedEmail = email.trim().toLowerCase();
			Farmer existing = farmers.findByEmail(normalizedEmail).orElse(null);
			if (existing != null) {
				if (!"ADMIN".equals(existing.getRole())) {
					throw new IllegalStateException("Configured admin email belongs to a non-admin account");
				}
				return; // Never reset an existing administrator's password on restart.
			}
			Farmer admin = new Farmer();
			admin.setFullName(fullName);
			admin.setEmail(normalizedEmail);
			admin.setPassword(encoder.encode(password));
			admin.setVerifiedVia("EMAIL");
			admin.setVerified(true);
			admin.setRole("ADMIN");
			admin.setCreatedAt(LocalDateTime.now());
			farmers.save(admin);
		};
	}
}
