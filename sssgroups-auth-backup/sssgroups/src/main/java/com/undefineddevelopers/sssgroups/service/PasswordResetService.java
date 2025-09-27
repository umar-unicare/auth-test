package com.undefineddevelopers.sssgroups.service;

import com.undefineddevelopers.sssgroups.model.PasswordResetToken;
import com.undefineddevelopers.sssgroups.model.User;
import com.undefineddevelopers.sssgroups.repository.PasswordResetTokenRepository;
import com.undefineddevelopers.sssgroups.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Jakarta Mail core classes
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.MessagingException;
import jakarta.mail.Message;

// Internet-specific address handling
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;
import java.util.Random;

@Service
@Transactional
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Value("${app.otp.ttl-minutes}")
    private int OTP_EXPIRY_MINUTES;

    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String otp = String.format("%06d", new Random().nextInt(999999));

        tokenRepository.deleteByUser(user);

        PasswordResetToken token = new PasswordResetToken(
                otp,
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES),
                user
        );
        tokenRepository.save(token);

        // Send OTP email async
        emailService.sendOtpEmail(user.getEmail(), user.getName(), otp, OTP_EXPIRY_MINUTES);
    }

    @Transactional
    public void resetPassword(String email, String otp, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByUserAndOtp(user, otp);
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Invalid OTP");
        }

        PasswordResetToken token = tokenOpt.get();
        if (token.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        tokenRepository.delete(token);
    }

    private void sendEmailWithOtp(String to, String otp) throws MessagingException {
        String host = "email-smtp.eu-north-1.amazonaws.com"; // Your AWS SES SMTP endpoint
        String username = "AKIAWMOJFEB3I74I6Y5U";
        String password = "BAdC2QBpZ77jM0C6Yi/zz1WrugcBdIf7lxPHKhWJqrrq";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.ssl.enable", "true"); // Use TLS Wrapper
        props.put("mail.smtp.port", "465");
        props.remove("mail.smtp.starttls.enable");


        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress("theleafshinobi13@gmail.com"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject("Password Reset OTP");
        message.setText("Your OTP is: " + otp + "\nIt will expire in " + OTP_EXPIRY_MINUTES + " minutes.");

        Transport.send(message);
    }
}