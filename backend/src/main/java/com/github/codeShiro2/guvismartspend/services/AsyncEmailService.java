package com.github.codeShiro2.guvismartspend.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AsyncEmailService {
    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String sender;

    @Async
    public void sendEmail(String to, String subject, String body){
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        javaMailSender.send(message);
    }

    @Async
    public void sendEmail(
            String email,
            String subject,
            String body,
            byte[] pdf,
            byte[] excel) {

        try {

            MimeMessage message = javaMailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(body);

            helper.addAttachment(
                    "expense-report.pdf",
                    new ByteArrayResource(pdf)
            );

            helper.addAttachment(
                    "expense-report.xlsx",
                    new ByteArrayResource(excel)
            );

            javaMailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Unable to send email.", e);
        }
    }
}
