package com.example.loginRegistration.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
	@NotBlank
	@Size(min = 3, max = 80)
	private String fullName;
	@Email
	private String email;
	@Pattern(regexp = "[6-9][0-9]{9}", message = "Mobile must be a valid 10 digit Indian number")
	private String mobileNumber;
	@NotBlank
	@Size(min = 8, max = 72)
	private String password;
	@NotBlank
	private String verificationMethod; // EMAIL or MOBILE
	private String addressLine;
	private String village;
	private String district;
	private String subDistrict;
	private String state;
	private String pincode;
	private String patta;
}
