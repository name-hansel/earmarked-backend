package com.earmarked.authentication.service.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;

@Service
@Profile("resend")
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {

    @Value("${app.mail.from}")
    private String from;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Override
    public void sendAccountActivationEmail(String email, String token) {
        String html = render("email/account-activation",
                Map.of("activationUrl", frontendUrl + "/activate-account?token=" + token));
        send(email, "Activate your earmarked account", html);
    }

    @Override
    public void sendAccountActivatedEmail(String email) {
        String html = render("email/account-activated",
                Map.of("loginUrl", frontendUrl + "/login"));
        send(email, "Account activated", html);
    }

    @Override
    public void sendForgotPasswordEmail(String email, String token) {
        String html = render("email/forgot-password",
                Map.of("resetUrl", frontendUrl + "/reset-password?token=" + token));
        send(email, "Reset your password", html);
    }

    @Override
    public void sendResetPasswordEmail(String email) {
        String html = render("email/password-changed",
                Map.of("loginUrl", frontendUrl + "/login"));
        send(email, "Password changed", html);
    }

    private void send(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to send email", e);
        }
    }

    private String render(String template, Map<String, Object> variables) {
        Context context = new Context();
        context.setVariables(variables);
        return templateEngine.process(template, context);
    }
}
