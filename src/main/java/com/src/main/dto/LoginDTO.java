package com.src.main.dto;

public class LoginDTO {

    private String identifier; // email for Doctor/Patient, username for Admin
    private String password;

    public String getIdentifier() {
        return identifier;
    }

    public String getPassword() {
        return password;
    }

}
