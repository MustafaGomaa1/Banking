package com.example.tutorial.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.tutorial.dto.user.AuthRequest;
import com.example.tutorial.dto.user.AuthResponse;
import com.example.tutorial.dto.user.RegisterRequest;
import com.example.tutorial.dto.user.RegisterResponse;
import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Role;
import com.example.tutorial.repository.UserRepository;
import com.example.tutorial.security.jwt.JwtService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
        @Mock
        private UserRepository userRepository;
        @Mock
        private JwtService jwtService;
        @Mock
        PasswordEncoder passwordEncoder;
        @Mock
        private AuthenticationManager authManager;
        @Mock
        private MailService mailService;

        @InjectMocks
        private AuthService authService;

        UserModel user = UserModel.builder()
                        .username("user")
                        .email("dummy@mail.com")
                        .password("pass")
                        .fullName("user name")
                        .role(Role.USER)
                        .build();

        RegisterRequest request = RegisterRequest.builder()
                        .username("user")
                        .fullName("user name")
                        .email("dummy@mail.com")
                        .password("pass")
                        .build();

        AuthRequest authRequest = AuthRequest.builder()
                        .username("user")
                        .password("pass")
                        .build();

        @SuppressWarnings("null")
        @Test
        public void RegisterUserTest_ReturnRegisterResponse() {
                when(userRepository.save(any(UserModel.class))).thenReturn(user);
                when(jwtService.generateToken(any(UserModel.class))).thenReturn("Generated-Token");
                when(passwordEncoder.encode(anyString())).thenReturn("encoded-Password");

                RegisterResponse response = authService.register(request);
                Assertions.assertThat(response).isNotNull();
                org.junit.jupiter.api.Assertions.assertEquals(user.getFullName(), response.getFullName());
                org.junit.jupiter.api.Assertions.assertEquals("User Registered Successfully token : Generated-Token",
                                response.getMessage());

                verify(userRepository, times(1)).save(any(UserModel.class));
                verify(mailService, times(1)).sendMailNotification(user.getEmail(),
                                "Congratulation For Register on our Site", "Register Successfully");
        }

        @Test
        public void AuthServiceTest_Login_UserNameNotFound() {
                when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
                UsernameNotFoundException exception = org.junit.jupiter.api.Assertions.assertThrows(
                                UsernameNotFoundException.class,
                                () -> authService.login(authRequest));
                org.junit.jupiter.api.Assertions.assertEquals(exception.getMessage(), "User Not Found");
                verifyNoInteractions(jwtService, mailService);
        }

        @SuppressWarnings("null")
        @Test
        public void AuthServiceTest_Login_Successfully() {
                when(userRepository.findByUsername(authRequest.getUsername())).thenReturn(Optional.of(user));
                when(jwtService.generateToken(any(UserModel.class))).thenReturn("token");

                AuthResponse response = authService.login(authRequest);
                Assertions.assertThat(response).isNotNull();
                org.junit.jupiter.api.Assertions.assertEquals(response.getMessage(),
                                "Login Successfully Token : token");

                verify(userRepository, times(1)).findByUsername(anyString());
                verify(mailService, times(1)).sendMailNotification(user.getEmail(),
                                "New Login On Your Account", "Login Successfully");

        }
}
