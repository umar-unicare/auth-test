package com.undefineddevelopers.sssgroups.service;

import com.undefineddevelopers.sssgroups.dto.RoleUpdateRequest;
import com.undefineddevelopers.sssgroups.dto.Signuprequest;
import com.undefineddevelopers.sssgroups.dto.UserEditRequest;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    String signup(Signuprequest signupRequest);
    void updateUserRoles(RoleUpdateRequest request);
    void deleteUser(Long id);
    void editUser(UserEditRequest request);
}