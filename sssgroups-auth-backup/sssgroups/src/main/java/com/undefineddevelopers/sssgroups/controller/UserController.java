package com.undefineddevelopers.sssgroups.controller;

import com.undefineddevelopers.sssgroups.dto.UserEditRequest;
import com.undefineddevelopers.sssgroups.model.User;
import com.undefineddevelopers.sssgroups.repository.UserRepository;
import com.undefineddevelopers.sssgroups.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication authentication) {
        String mobileNumber = authentication.getName();
        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    @PutMapping("/edit")
    public ResponseEntity<String> editUser(@RequestBody UserEditRequest request) {
        userService.editUser(request);
        return ResponseEntity.ok("User updated successfully");
    }
}
