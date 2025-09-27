package com.undefineddevelopers.sssgroups.dto;

import lombok.Data;

@Data
public class UserEditRequest {
    private String mobileNumber; // identify user
    private String name;         // new username
}
