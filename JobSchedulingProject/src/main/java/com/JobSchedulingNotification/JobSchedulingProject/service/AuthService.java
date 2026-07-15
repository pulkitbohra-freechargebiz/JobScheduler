package com.JobSchedulingNotification.JobSchedulingProject.service;

import com.JobSchedulingNotification.JobSchedulingProject.constants.ErrorCodes;
import com.JobSchedulingNotification.JobSchedulingProject.constants.RoleConstants;
import com.JobSchedulingNotification.JobSchedulingProject.dto.request.LoginRequest;
import com.JobSchedulingNotification.JobSchedulingProject.dto.request.RegisterRequest;
import com.JobSchedulingNotification.JobSchedulingProject.dto.response.LoginResponse;
import com.JobSchedulingNotification.JobSchedulingProject.dto.response.RegisterResponse;
import com.JobSchedulingNotification.JobSchedulingProject.entity.Role;
import com.JobSchedulingNotification.JobSchedulingProject.entity.User;
import com.JobSchedulingNotification.JobSchedulingProject.exception.AppException;
import com.JobSchedulingNotification.JobSchedulingProject.repository.RoleRepository;
import com.JobSchedulingNotification.JobSchedulingProject.repository.UserRepository;
import com.JobSchedulingNotification.JobSchedulingProject.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    String man=RoleConstants.Manager;
    public RegisterResponse register(RegisterRequest request){

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AppException(ErrorCodes.EMAIL_ALREADY_EXISTS_CODE, ErrorCodes.EMAIL_ALREADY_EXISTS_MSG, 400);
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new AppException(ErrorCodes.VALIDATION_ERROR_CODE, "Username already exists", 400);
        }

        Role role = roleRepository.findByName(RoleConstants.Basic_User)
                .orElseThrow(()-> new AppException(ErrorCodes.ROLE_MISSING_CODE, ErrorCodes.ROLE_MISSING_MSG, 404));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(role);

        userRepository.save(user);

        return new RegisterResponse("User registered successfully", user.getUsername(), user.getUserId(), user.getEmail());
    }

    public LoginResponse login(LoginRequest request){
        User user= userRepository.findByEmail(request.getEmail()).orElseThrow(()-> new AppException(ErrorCodes.USER_NOT_FOUND_CODE,ErrorCodes.USER_NOT_FOUND_MSG,404));

        if(!encoder.matches(request.getPassword(),user.getPassword())){
            throw new AppException(ErrorCodes.INVALID_CREDENTIALS_CODE,ErrorCodes.INVALID_CREDENTIALS_MSG,401);
        }

        String token=jwtTokenProvider.generateToken(String.valueOf(user.getUserId()), user.getRole().getName());
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setUserID(user.getUserId());
        response.setEmail(user.getEmail());

        return response;
    }
}
