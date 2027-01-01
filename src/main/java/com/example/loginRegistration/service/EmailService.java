package com.example.loginRegistration.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
	private final JavaMailSender sender;
	// @Value("${spring.mail.username:}")
	// private String from;

	public EmailService(JavaMailSender sender) {
		this.sender = sender;
	}

	public void sendOtp(String email, String otp) {
		SimpleMailMessage m = new SimpleMailMessage();
		if (email != null && !email.isBlank())
			m.setFrom(email);
		m.setTo(email);
		m.setSubject("Farmer account verification OTP");
		m.setText("Your OTP is " + otp + ". It expires in 5 minutes. Do not share it.");
		sender.send(m);
	}
}
