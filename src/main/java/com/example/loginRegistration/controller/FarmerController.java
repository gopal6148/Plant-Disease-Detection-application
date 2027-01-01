package com.example.loginRegistration.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.example.loginRegistration.entity.Farmer;
import com.example.loginRegistration.repository.FarmerRepository;

@RestController
@RequestMapping("/farmers")
public class FarmerController {
	private final FarmerRepository repo;

	public FarmerController(FarmerRepository r) {
		repo = r;
	}

	@GetMapping("/me")
	@Transactional(readOnly = true)
	public Object me(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
		Farmer f = repo.findByEmail(principal.getUsername()).or(() -> repo.findByMobileNumber(principal.getUsername()))
				.orElseThrow();
		return java.util.Map.of("id", f.getId(), "fullName", f.getFullName(), "email",
				f.getEmail() == null ? "" : f.getEmail(), "mobileNumber",
				f.getMobileNumber() == null ? "" : f.getMobileNumber(), "verifiedVia", f.getVerifiedVia(), "address",
				f.getAddress() == null ? java.util.Map.of()
						: java.util.Map.of("addressLine", safe(f.getAddress().getAddressLine()), "village",
								safe(f.getAddress().getVillage()), "district", safe(f.getAddress().getDistrict()),
								"subDistrict", safe(f.getAddress().getSubDistrict()), "state",
								safe(f.getAddress().getState()), "pincode", safe(f.getAddress().getPincode()), "patta",
								safe(f.getAddress().getPatta())));
	}

	private String safe(String s) {
		return s == null ? "" : s;
	}
}
