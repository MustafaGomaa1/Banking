package com.example.bank.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.bank.dto.user.AuthRequest;
import com.example.bank.dto.user.AuthResponse;
import com.example.bank.dto.user.RegisterRequest;
import com.example.bank.dto.user.RegisterResponse;
import com.example.bank.model.UserModel;
import com.example.bank.model.enums.Role;
import com.example.bank.repository.UserRepository;
import com.example.bank.security.jwt.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final JwtService jwtService;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authManager;
        private final MailService mailService;

        @SuppressWarnings("null")
        public RegisterResponse register(RegisterRequest request) {
                UserModel user = UserModel.builder()
                                .username(request.getUsername())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .email(request.getEmail())
                                .fullName(request.getFullName())
                                .role(Role.USER)
                                .build();
                userRepository.save(user);
                String jwtToken = jwtService.generateToken(user);
                mailService.sendMailNotification(user.getEmail(), "Congratulation For Register on our Site",
                                "Register Successfully");
                return RegisterResponse.builder()
                                .fullName(user.getFullName())
                                .message(jwtToken)
                                .build();
        }

        public AuthResponse login(AuthRequest request) {
                authManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
                UserModel user = userRepository.findByUsername(request.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));
                String jwtToken = jwtService.generateToken(user);
                mailService.sendMailNotification(user.getEmail(), "New Login On Your Account", "Login Successfully");
                return AuthResponse.builder()
                                .message(jwtToken)
                                .build();
        }
}
