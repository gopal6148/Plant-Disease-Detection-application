package com.example.loginRegistration.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpRequest {
	@NotBlank
	private String identifier;
	@NotBlank
	@Pattern(regexp = "[0-9]{6}")
	private String otp;
}
