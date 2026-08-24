package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.auth.LoginRequest;
import com.ruan.jobagent.dto.auth.LoginResponse;
import com.ruan.jobagent.entity.UserAccount;
import com.ruan.jobagent.exception.auth.InvalidCredentialsException;
import com.ruan.jobagent.exception.auth.LoginException;
import com.ruan.jobagent.exception.auth.UnsupportedEmailDomainException;
import com.ruan.jobagent.repository.UserAccountRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class LoginService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        try {
            validateDomain(email);

            UserAccount userAccount = userAccountRepository.findByEmail(email)
                    .orElseThrow(this::invalidCredentials);

            if (!passwordEncoder.matches(request.getPassword(), userAccount.getPasswordHash())) {
                throw invalidCredentials();
            }

            String token = jwtService.generateToken(userAccount);
            return new LoginResponse(
                    "登录成功",
                    token,
                    "Bearer",
                    jwtService.getExpirationSeconds(),
                    email
            );
        } catch (UnsupportedEmailDomainException | InvalidCredentialsException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new LoginException("登录失败，请稍后重试", error);
        } catch (RuntimeException error) {
            throw new LoginException("登录失败，请稍后重试", error);
        }
    }

    private void validateDomain(String email) {
        if (!email.endsWith("@qq.com") && !email.endsWith("@163.com")) {
            throw new UnsupportedEmailDomainException("目前只支持QQ邮箱和163邮箱");
        }
    }

    private InvalidCredentialsException invalidCredentials() {
        return new InvalidCredentialsException("邮箱或密码错误");
    }
}
