package com.example.loginRegistration.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "refresh_tokens", indexes = @Index(name = "idx_refresh_token_hash", columnList = "token_hash", unique = true))
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "farmer_id", nullable = false)
	private Farmer farmer;
	@Column(name = "token_hash", nullable = false, length = 64, unique = true)
	private String tokenHash;
	@Column(nullable = false)
	private LocalDateTime expiresAt;
	@Column(nullable = false)
	private boolean revoked = false;
	@Column(nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
}
