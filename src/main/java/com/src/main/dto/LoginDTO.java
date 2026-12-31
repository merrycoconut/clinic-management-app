package com.src.main.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginDTO {

    @NotBlank(message = "Identifier cannot be blank")
    private String identifier; // email for Doctor/Patient, username for Admin

    @NotBlank(message = "Password cannot be blank")
    private String password;

    public String getIdentifier() {
        return identifier;
    }

    public String getPassword() {
        return password;
    }

}
