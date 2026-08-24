package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.auth.CurrentUserResponse;
import com.ruan.jobagent.dto.auth.LoginRequest;
import com.ruan.jobagent.dto.auth.LoginResponse;
import com.ruan.jobagent.dto.auth.RegisterRequest;
import com.ruan.jobagent.dto.auth.RegisterResponse;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import com.ruan.jobagent.service.CurrentUserService;
import com.ruan.jobagent.service.LoginService;
import com.ruan.jobagent.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final CurrentUserService currentUserService;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService,
            CurrentUserService currentUserService) {
        this.registrationService = registrationService;
        this.loginService = loginService;
        this.currentUserService = currentUserService;
    }

    @PostMapping(value = "/register", produces = "application/json;charset=UTF-8")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return registrationService.register(request);
    }

    @PostMapping(value = "/login", produces = "application/json;charset=UTF-8")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }

    @GetMapping(value = "/me", produces = "application/json;charset=UTF-8")
    public CurrentUserResponse getCurrentUser(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return currentUserService.getCurrentUser(userId);
    }
}
