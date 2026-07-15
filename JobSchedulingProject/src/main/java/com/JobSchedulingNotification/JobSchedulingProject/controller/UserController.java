package com.JobSchedulingNotification.JobSchedulingProject.controller;

import com.JobSchedulingNotification.JobSchedulingProject.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    @PutMapping("/upgrade/{userId}")
    public String upgradeRole(@PathVariable String userId, @RequestParam String role) {
        UUID userUuid;
        if(role.equalsIgnoreCase("admin")){
            return "Cannot Upgrade to Admin";
        }
        try {
            userUuid = UUID.fromString(userId);
        } catch (Exception e) {
            throw new RuntimeException("Invalid UUID format");
        }

        log.info("Role upgrade API called for userId={}, requestedRole={}", userId, role);

        return userService.upgradeRole(userUuid, role);
    }
}
