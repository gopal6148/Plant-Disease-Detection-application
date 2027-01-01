package com.example.loginRegistration.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.loginRegistration.entity.Farmer;

public interface FarmerRepository extends JpaRepository<Farmer, Long> {
	Optional<Farmer> findByEmail(String email);

	Optional<Farmer> findByMobileNumber(String mobile);

	boolean existsByEmail(String email);

	boolean existsByMobileNumber(String mobile);

	List<Farmer> findAllByRole(String role);

	long countByRole(String role);
}
