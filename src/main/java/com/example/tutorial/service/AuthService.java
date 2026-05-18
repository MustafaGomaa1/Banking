package com.example.tutorial.service;

import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.tutorial.dto.user.AuthRequest;
import com.example.tutorial.dto.user.AuthResponse;
import com.example.tutorial.dto.user.RegisterRequest;
import com.example.tutorial.dto.user.RegisterResponse;
import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Role;
import com.example.tutorial.repository.UserRepository;
import com.example.tutorial.security.jwt.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final JwtService jwtService;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authManager;
        private final MailSender mailSender;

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
                SimpleMailMessage message = new SimpleMailMessage();
                message.setSubject("Register Success");
                message.setText("Congratulation For Register on our Site");
                message.setTo(user.getEmail());
                mailSender.send(message);
                return RegisterResponse.builder()
                                .fullName(user.getFullName())
                                .message("User Registered Successfully token : " + jwtToken)
                                .build();
        }

        public AuthResponse login(AuthRequest request) {
                authManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
                UserModel user = userRepository.findByUsername(request.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));
                String jwtToken = jwtService.generateToken(user);
                SimpleMailMessage message = new SimpleMailMessage();
                message.setSubject("Login Alert");
                message.setText("New Login On Your Account");
                message.setTo(user.getEmail());
                mailSender.send(message);
                return AuthResponse.builder()
                                .message("Login Successfully Token : " + jwtToken)
                                .build();
        }
}
