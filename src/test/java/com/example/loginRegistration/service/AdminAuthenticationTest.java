package com.example.loginRegistration.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.loginRegistration.dto.LoginRequest;
import com.example.loginRegistration.entity.Farmer;
import com.example.loginRegistration.repository.FarmerRepository;
import com.example.loginRegistration.repository.RefreshTokenRepository;
import com.example.loginRegistration.security.JwtService;

class AdminAuthenticationTest {
    private FarmerService farmerService;
    private AuthService auth;
    private FarmerRepository farmerRepository;

    @BeforeEach void setup() {
        farmerService = mock(FarmerService.class);
        farmerRepository = mock(FarmerRepository.class);
        auth = new AuthService(farmerService, farmerRepository, mock(RefreshTokenRepository.class),
                new BCryptPasswordEncoder(), mock(JwtService.class));
    }

    @Test void farmerLoginMustRejectAdminAccount() {
        Farmer admin = new Farmer(); admin.setRole("ADMIN");
        when(farmerService.find("admin@example.com")).thenReturn(admin);
        LoginRequest request = new LoginRequest(); request.setIdentifier("admin@example.com"); request.setPassword("secret123");
        assertThrows(IllegalArgumentException.class, () -> auth.login(request));
    }

    @Test void adminLoginMustRejectFarmerAccount() {
        Farmer farmer = new Farmer(); farmer.setRole("FARMER");
        when(farmerService.find("farmer@example.com")).thenReturn(farmer);
        LoginRequest request = new LoginRequest(); request.setIdentifier("farmer@example.com"); request.setPassword("secret123");
        assertThrows(IllegalArgumentException.class, () -> auth.adminLogin(request));
    }
}
