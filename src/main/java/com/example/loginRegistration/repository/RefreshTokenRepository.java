package com.example.loginRegistration.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.loginRegistration.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	Optional<RefreshToken> findByTokenHashAndRevokedFalse(String hash);

	void deleteAllByFarmerId(Long farmerId);
}
