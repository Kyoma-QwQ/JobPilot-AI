package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.auth.SendVerificationCodeResponse;
import com.ruan.jobagent.entity.EmailVerificationCode;
import com.ruan.jobagent.exception.auth.EmailDeliveryException;
import com.ruan.jobagent.exception.auth.UnsupportedEmailDomainException;
import com.ruan.jobagent.exception.auth.VerificationCodeRateLimitException;
import com.ruan.jobagent.repository.EmailVerificationCodeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class EmailVerificationCodeService {

    private static final long EXPIRES_IN_SECONDS = 300;
    private static final long RESEND_AFTER_SECONDS = 60;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;
    private final EmailVerificationCodeRepository verificationCodeRepository;
    private final String senderAddress;

    public EmailVerificationCodeService(
            JavaMailSender mailSender,
            EmailVerificationCodeRepository verificationCodeRepository,
            @Value("${spring.mail.username}") String senderAddress) {
        this.mailSender = mailSender;
        this.verificationCodeRepository = verificationCodeRepository;
        this.senderAddress = senderAddress;
    }

    public SendVerificationCodeResponse sendCode(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        validateDomain(normalizedEmail);
        checkResendInterval(normalizedEmail);

        String code = String.format(Locale.ROOT, "%06d", SECURE_RANDOM.nextInt(1_000_000));
        sendEmail(normalizedEmail, code);

        LocalDateTime sentAt = LocalDateTime.now();
        EmailVerificationCode verificationCode = new EmailVerificationCode(
                normalizedEmail,
                code,
                sentAt.plusSeconds(EXPIRES_IN_SECONDS)
        );
        verificationCodeRepository.save(verificationCode);

        return new SendVerificationCodeResponse(
                "验证码已发送",
                EXPIRES_IN_SECONDS,
                RESEND_AFTER_SECONDS
        );
    }

    private void validateDomain(String email) {
        if (!email.endsWith("@qq.com") && !email.endsWith("@163.com")) {
            throw new UnsupportedEmailDomainException("目前只支持QQ邮箱和163邮箱");
        }
    }

    private void checkResendInterval(String email) {
        LocalDateTime now = LocalDateTime.now();
        verificationCodeRepository.findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                .ifPresent(latestCode -> {
                    long elapsedSeconds = Duration.between(latestCode.getCreatedAt(), now).getSeconds();
                    if (elapsedSeconds < RESEND_AFTER_SECONDS) {
                        long remainingSeconds = RESEND_AFTER_SECONDS - Math.max(0, elapsedSeconds);
                        throw new VerificationCodeRateLimitException(
                                "发送过于频繁，请" + remainingSeconds + "秒后再试"
                        );
                    }
                });
    }

    private void sendEmail(String recipient, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("求职助手邮箱验证码");
        message.setText(
                "你的邮箱验证码是：" + code + "\n\n"
                        + "验证码5分钟内有效。\n"
                        + "如果不是本人操作，请忽略此邮件。"
        );

        try {
            mailSender.send(message);
        } catch (MailException error) {
            throw new EmailDeliveryException("验证码发送失败，请稍后重试", error);
        }
    }
}
