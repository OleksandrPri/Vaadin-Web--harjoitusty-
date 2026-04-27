package fi.harjoitustyo.studyhub.service;

import fi.harjoitustyo.studyhub.domain.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String adminEmail;
    private final String publicUrl;

    public MailService(JavaMailSender mailSender,
                       @Value("${app.admin-email}") String adminEmail,
                       @Value("${app.public-url}") String publicUrl) {
        this.mailSender = mailSender;
        this.adminEmail = adminEmail;
        this.publicUrl = publicUrl;
    }

    public void notifyAdminAboutNewUser(AppUser user) {
        send(adminEmail, "harjoitustyö: new user",
                "New user registered: " + user.getUsername() + " <" + user.getEmail() + ">");
    }

    public void sendPasswordReset(AppUser user, String token) {
        send(user.getEmail(), "harjoitustyö password reset",
                "Use this reset token in the password reset page: " + token
                        + "\nPage: " + publicUrl + "/password-reset");
    }

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (MailException ex) {
            log.warn("Email delivery skipped: {}", ex.getMessage());
        }
    }
}
