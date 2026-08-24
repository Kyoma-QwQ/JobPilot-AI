package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.auth.RegisterRequest;
import com.ruan.jobagent.dto.auth.RegisterResponse;
import com.ruan.jobagent.entity.EmailVerificationCode;
import com.ruan.jobagent.entity.UserAccount;
import com.ruan.jobagent.exception.auth.EmailAlreadyRegisteredException;
import com.ruan.jobagent.exception.auth.RegistrationException;
import com.ruan.jobagent.exception.auth.UnsupportedEmailDomainException;
import com.ruan.jobagent.exception.auth.VerificationCodeException;
import com.ruan.jobagent.repository.EmailVerificationCodeRepository;
import com.ruan.jobagent.repository.UserAccountRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UserAccountRepository userAccountRepository;
    private final EmailVerificationCodeRepository verificationCodeRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserAccountRepository userAccountRepository,
            EmailVerificationCodeRepository verificationCodeRepository,
            PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.verificationCodeRepository = verificationCodeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        try {
            validateDomain(email);
            checkEmailAvailable(email);

            EmailVerificationCode verificationCode = verificationCodeRepository
                    .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                    .orElseThrow(() -> new VerificationCodeException("请先获取邮箱验证码"));

            validateVerificationCode(verificationCode, request.getVerificationCode());

            String passwordHash = passwordEncoder.encode(request.getPassword());
            UserAccount userAccount = new UserAccount(passwordHash, email);
            userAccountRepository.saveAndFlush(userAccount);

            verificationCode.setUsed(true);
            verificationCodeRepository.saveAndFlush(verificationCode);

            return new RegisterResponse("注册成功", email);
        } catch (UnsupportedEmailDomainException
                 | EmailAlreadyRegisteredException
                 | VerificationCodeException error) {
            throw error;
        } catch (DataIntegrityViolationException error) {
            throw new EmailAlreadyRegisteredException("该邮箱已注册", error);
        } catch (DataAccessException error) {
            throw new RegistrationException("注册失败，请稍后重试", error);
        } catch (RuntimeException error) {
            throw new RegistrationException("注册失败，请稍后重试", error);
        }
    }

    private void validateDomain(String email) {
        if (!email.endsWith("@qq.com") && !email.endsWith("@163.com")) {
            throw new UnsupportedEmailDomainException("目前只支持QQ邮箱和163邮箱");
        }
    }

    private void checkEmailAvailable(String email) {
        if (userAccountRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException("该邮箱已注册");
        }
    }

    private void validateVerificationCode(
            EmailVerificationCode verificationCode,
            String submittedCode) {
        if (!verificationCode.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new VerificationCodeException("验证码已过期，请重新获取");
        }
        if (!verificationCode.getCode().equals(submittedCode)) {
            throw new VerificationCodeException("验证码错误");
        }
    }
}
