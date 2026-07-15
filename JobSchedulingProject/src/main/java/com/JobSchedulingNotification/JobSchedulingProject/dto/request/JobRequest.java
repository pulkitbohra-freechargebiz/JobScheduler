package com.JobSchedulingNotification.JobSchedulingProject.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class JobRequest {
    @NotBlank(message = " required")
    private String name;
    @NotBlank(message = "  required")
    private String cronExpression;
    @NotBlank(message = " required")
    private String webHookUrl;
}
