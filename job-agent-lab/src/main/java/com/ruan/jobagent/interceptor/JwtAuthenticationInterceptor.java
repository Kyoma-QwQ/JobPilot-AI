package com.ruan.jobagent.interceptor;

import com.ruan.jobagent.entity.UserAccount;
import com.ruan.jobagent.exception.AuthenticationRequiredException;
import com.ruan.jobagent.repository.UserAccountRepository;
import com.ruan.jobagent.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    public static final String USER_ID_ATTRIBUTE = "authenticatedUserId";
    public static final String USER_EMAIL_ATTRIBUTE = "authenticatedUserEmail";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserAccountRepository userAccountRepository;

    public JwtAuthenticationInterceptor(
            JwtService jwtService,
            UserAccountRepository userAccountRepository) {
        this.jwtService = jwtService;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null
                || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            throw authenticationRequired();
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw authenticationRequired();
        }

        JwtService.JwtPrincipal principal = jwtService.verifyToken(token);
        UserAccount userAccount = userAccountRepository.findById(principal.userId())
                .orElseThrow(this::authenticationRequired);

        if (!userAccount.getEmail().equalsIgnoreCase(principal.email())) {
            throw authenticationRequired();
        }

        request.setAttribute(USER_ID_ATTRIBUTE, userAccount.getId());
        request.setAttribute(USER_EMAIL_ATTRIBUTE, userAccount.getEmail());
        return true;
    }

    private AuthenticationRequiredException authenticationRequired() {
        return new AuthenticationRequiredException("请先登录或登录已过期");
    }
}
