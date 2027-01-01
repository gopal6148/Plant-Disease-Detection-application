package com.example.loginRegistration.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach; import org.junit.jupiter.api.Test; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.loginRegistration.dto.*; import com.example.loginRegistration.entity.Farmer; import com.example.loginRegistration.repository.FarmerRepository;
class FarmerServiceTest {
 private FarmerRepository repo; private EmailService email; private SmsOtpSender sms; private FarmerService service;
 @BeforeEach void setup(){repo=mock(FarmerRepository.class);email=mock(EmailService.class);sms=mock(SmsOtpSender.class);service=new FarmerService(repo,new BCryptPasswordEncoder(),email,sms);}
 @Test void rejectsMissingSelectedEmail(){RegisterRequest r=new RegisterRequest();r.setFullName("Test Farmer");r.setPassword("Password123");r.setVerificationMethod("EMAIL");assertThrows(IllegalArgumentException.class,()->service.register(r));}
 @Test void rejectsInvalidVerificationMethod(){RegisterRequest r=new RegisterRequest();r.setFullName("Test Farmer");r.setPassword("Password123");r.setVerificationMethod("WHATSAPP");assertThrows(IllegalArgumentException.class,()->service.register(r));}
 @Test void registrationWithEmailPersistsAndSendsOtp(){RegisterRequest r=new RegisterRequest();r.setFullName("Test Farmer");r.setEmail("farmer@example.com");r.setPassword("Password123");r.setVerificationMethod("EMAIL");when(repo.existsByEmail(any())).thenReturn(false);when(repo.existsByMobileNumber(any())).thenReturn(false);service.register(r);verify(repo).save(any(Farmer.class));verify(email).sendOtp(eq("farmer@example.com"),any());}
 @Test void registrationWithMobileSendsSmsOtp(){RegisterRequest r=new RegisterRequest();r.setFullName("Test Farmer");r.setMobileNumber("9876543210");r.setPassword("Password123");r.setVerificationMethod("MOBILE");when(repo.existsByEmail(any())).thenReturn(false);when(repo.existsByMobileNumber(any())).thenReturn(false);service.register(r);verify(sms).send(eq("9876543210"),any());}
}
