package com.undefineddevelopers.sssgroups.service.impl;

import com.undefineddevelopers.sssgroups.dto.RoleUpdateRequest;
import com.undefineddevelopers.sssgroups.dto.Signuprequest;
import com.undefineddevelopers.sssgroups.dto.UserEditRequest;
import com.undefineddevelopers.sssgroups.model.User;
import com.undefineddevelopers.sssgroups.repository.UserRepository;
import com.undefineddevelopers.sssgroups.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public String signup(Signuprequest signupRequest) {
        if (userRepository.existsByMobileNumber(signupRequest.getMobileNumber())) {
            throw new RuntimeException("Mobile number already registered.");
        }

        User user = new User();
        user.setName(signupRequest.getName());
        user.setMobileNumber(signupRequest.getMobileNumber());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));

        userRepository.save(user);

        return "User registered successfully!";
    }
    @Override
    public void updateUserRoles(RoleUpdateRequest request) {
        User user = userRepository.findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setRoles(request.getRoles());
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UsernameNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public void editUser(UserEditRequest request) {
        User user = userRepository.findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setName(request.getName()); // only update username
        userRepository.save(user);
    }

}
