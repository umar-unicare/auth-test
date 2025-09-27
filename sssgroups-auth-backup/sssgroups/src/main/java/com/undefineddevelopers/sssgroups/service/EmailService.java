package com.undefineddevelopers.sssgroups.service;

public interface EmailService {
    void sendOtpEmail(String to, String displayName, String otp, int ttlMinutes);
}
