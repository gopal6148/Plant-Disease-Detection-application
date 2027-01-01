package com.example.loginRegistration.entity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmers")
@Getter
@Setter
@NoArgsConstructor
public class Farmer implements UserDetails {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 80)
	private String fullName;
	@Column(unique = true, length = 120)
	private String email;
	@Column(unique = true, length = 10)
	private String mobileNumber;
	@Column(nullable = false)
	private String password;
	@Column(nullable = false, length = 20)
	private String verifiedVia;
	@Column(nullable = false)
	private boolean verified = false;
	@Column(nullable = false, length = 20)
	private String role = "FARMER";
	private String otpHash;
	private LocalDateTime otpExpiresAt;
	private int otpAttempts;
	private LocalDateTime createdAt = LocalDateTime.now();
	@OneToOne(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private FarmerAddress address;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role));
	}

	@Override
	public String getUsername() {
		return verifiedVia.equals("EMAIL") ? email : mobileNumber;
	}

	@Override
	public boolean isEnabled() {
		return verified;
	}
}
