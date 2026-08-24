package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.auth.CurrentUserResponse;
import com.ruan.jobagent.entity.UserAccount;
import com.ruan.jobagent.exception.AuthenticationRequiredException;
import com.ruan.jobagent.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrentUserService {

    private final UserAccountRepository userAccountRepository;

    public CurrentUserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationRequiredException("请先登录或登录已过期"));

        return new CurrentUserResponse(
                userAccount.getId(),
                userAccount.getEmail(),
                userAccount.getUsername()
        );
    }
}
