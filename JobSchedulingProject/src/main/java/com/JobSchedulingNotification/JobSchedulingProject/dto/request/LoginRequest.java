package com.JobSchedulingNotification.JobSchedulingProject.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
    @NotBlank(message=" is requried")
    @Email(message="Invalid email format")
    private String email;

    @NotBlank(message=" required")
    private String password;
}
