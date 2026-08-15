package com.example.tutorial.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;

    MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async("emailExecutor")
    public void sendMailNotification(String email, String message, String purpose) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setSubject(purpose);
            mail.setText(purpose + "/n" + message);
            mail.setTo(email);
            mailSender.send(mail);
        } catch (Exception e) {
            log.error("fail to send email message to " + email);
        }
    }
}
