package com.emailautomation.backend.service;

import com.emailautomation.backend.dto.AuthResponse;
import com.emailautomation.backend.dto.LoginRequest;
import com.emailautomation.backend.dto.RegisterRequest;
import com.emailautomation.backend.dto.UserDto;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.exception.DuplicateResourceException;
import com.emailautomation.backend.exception.InvalidCredentialsException;
import com.emailautomation.backend.repository.UserRepository;
import com.emailautomation.backend.security.CustomUserDetails;
import com.emailautomation.backend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("testuser", "test@test.com", "Password@123", "Test User");
        loginRequest = new LoginRequest("test@test.com", "Password@123");
        
        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@test.com")
                .password("hashedPassword")
                .fullName("Test User")
                .role(Role.USER)
                .isActive(true)
                .build();
                
        customUserDetails = new CustomUserDetails(user);
    }

    @Test
    void register_Success() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userRepository.findByUsername(registerRequest.getUsername())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDto response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        assertEquals("test@test.com", response.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_Failure_DuplicateEmail() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(registerRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        
        when(jwtUtil.generateToken(customUserDetails)).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(customUserDetails)).thenReturn("refresh-token");

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("testuser", response.getUser().getUsername());
    }

    @Test
    void login_Failure_WrongPassword() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));
    }
}
