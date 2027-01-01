package com.example.loginRegistration.service;

public interface SmsOtpSender {
	void send(String mobileNumber, String otp);
}
