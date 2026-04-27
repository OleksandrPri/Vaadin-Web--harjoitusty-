package fi.harjoitustyo.studyhub.service;

import fi.harjoitustyo.studyhub.domain.AppUser;
import fi.harjoitustyo.studyhub.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Service
public class UserService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public UserService(AppUserRepository users, PasswordEncoder passwordEncoder, MailService mailService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Transactional
    public AppUser register(String username, String email, String displayName, String password) {
        if (users.existsByUsername(username) || users.existsByEmail(email)) {
            throw new IllegalArgumentException("Username or email already exists");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRoles(Set.of("USER"));
        AppUser saved = users.save(user);
        mailService.notifyAdminAboutNewUser(saved);
        return saved;
    }

    @Transactional
    public String createPasswordResetToken(String email) {
        AppUser user = users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Email not found"));
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        mailService.sendPasswordReset(user, token);
        return token;
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        AppUser user = users.findByResetToken(token).orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        if (user.getResetTokenExpiresAt() == null || user.getResetTokenExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Token has expired");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiresAt(null);
    }

    @Transactional
    public void updateProfileImage(String username, String path) {
        AppUser user = users.findByUsername(username).orElseThrow();
        user.setProfileImagePath(path);
    }
}
