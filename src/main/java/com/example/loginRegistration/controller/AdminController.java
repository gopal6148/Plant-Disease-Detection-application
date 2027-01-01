package com.example.loginRegistration.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.loginRegistration.entity.Farmer;
import com.example.loginRegistration.repository.FarmerRepository;
import com.example.loginRegistration.repository.RefreshTokenRepository;

@RestController
@RequestMapping("/admin")
public class AdminController {
	private final FarmerRepository farmers;
	private final RefreshTokenRepository refreshTokens;

	public AdminController(FarmerRepository farmers, RefreshTokenRepository refreshTokens) {
		this.farmers = farmers;
		this.refreshTokens = refreshTokens;
	}

	@GetMapping("/dashboard")
	public Map<String, Object> dashboard() {
		return Map.of("totalFarmers", farmers.countByRole("FARMER"), "verifiedFarmers",
				farmers.findAllByRole("FARMER").stream().filter(Farmer::isVerified).count());
	}

	@GetMapping("/farmers")
	public List<Map<String, Object>> farmers() {
		return farmers.findAllByRole("FARMER").stream()
				.map(f -> Map.<String, Object>of("id", f.getId(), "fullName", f.getFullName(), "email",
						f.getEmail() == null ? "" : f.getEmail(), "mobileNumber",
						f.getMobileNumber() == null ? "" : f.getMobileNumber(), "verified", f.isVerified()))
				.toList();
	}

	@DeleteMapping("/farmers/{id}")
	@Transactional
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteFarmer(@PathVariable Long id) {
		Farmer farmer = farmers.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));
		if (!"FARMER".equals(farmer.getRole()))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin accounts cannot be deleted here");
		refreshTokens.deleteAllByFarmerId(id);
		farmers.delete(farmer);
	}
}
