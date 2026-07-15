package com.JobSchedulingNotification.JobSchedulingProject.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RegisterRequest {
    @NotBlank(message = " required")
    @Email(message = "Invalid format")
    private String email;

    @NotBlank(message = " required")
    private String username;

    @NotBlank(message = " required")
    @Size(min = 8, message = "must be at least 8 characters long")
    private String password;
}
