package com.example.loginRegistration.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
	@NotBlank
	private String identifier;
	@NotBlank
	private String password;
}
