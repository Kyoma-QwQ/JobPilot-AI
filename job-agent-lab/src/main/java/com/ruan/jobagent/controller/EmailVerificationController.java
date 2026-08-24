package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.auth.SendVerificationCodeRequest;
import com.ruan.jobagent.dto.auth.SendVerificationCodeResponse;
import com.ruan.jobagent.service.EmailVerificationCodeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/email-codes")
public class EmailVerificationController {

    private final EmailVerificationCodeService verificationCodeService;

    public EmailVerificationController(EmailVerificationCodeService verificationCodeService) {
        this.verificationCodeService = verificationCodeService;
    }

    @PostMapping(value = "/send", produces = "application/json;charset=UTF-8")
    public SendVerificationCodeResponse sendCode(
            @Valid @RequestBody SendVerificationCodeRequest request) {
        return verificationCodeService.sendCode(request.getEmail());
    }
}
