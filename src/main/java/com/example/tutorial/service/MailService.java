package com.example.tutorial.service;

import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class MailService {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private final MailSender mailSender;

    @Async("emailExecutor")
    public void sendMailNotification(String email, String message, String purpose) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            log.info("Creating mail sender Obj");
            mail.setSubject(purpose);
            log.info("Creating mail sender Set subject");
            mail.setText(purpose + "\n" + message);
            log.info("Creating mail sender body");
            mail.setTo(email);
            log.info("Creating mail sender destination");
            mailSender.send(mail);
            log.info("send the mail");
        } catch (Exception e) {
            log.error("fail to send email message to " + email);
        }
    }
}
