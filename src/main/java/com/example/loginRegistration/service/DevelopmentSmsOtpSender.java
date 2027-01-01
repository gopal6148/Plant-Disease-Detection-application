package com.example.loginRegistration.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "otp.sms.mode", havingValue = "development", matchIfMissing = true)
public class DevelopmentSmsOtpSender implements SmsOtpSender {
	private static final Logger log = LoggerFactory.getLogger(DevelopmentSmsOtpSender.class);

	public void send(String mobile, String otp) {
		log.warn("DEVELOPMENT ONLY: OTP for {} is {}. Configure a real SMS provider before production.", mobile, otp);
	}
}
