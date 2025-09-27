package com.undefineddevelopers.sssgroups.config;

import com.undefineddevelopers.sssgroups.model.User;
import com.undefineddevelopers.sssgroups.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CreateDefaultAdmin implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String mobile = "9999999999";
        if (userRepository.findByMobileNumber(mobile).isEmpty()) {
            User superAdmin = User.builder()
                    .name("Super Admin")
                    .mobileNumber(mobile)
                    .password(passwordEncoder.encode("superadmin123"))
                    .roles("SUPERADMIN")
                    .build();
            userRepository.save(superAdmin);

        }
    }
}
