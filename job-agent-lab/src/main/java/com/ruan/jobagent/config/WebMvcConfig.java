package com.ruan.jobagent.config;

import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtAuthenticationInterceptor jwtAuthenticationInterceptor;

    public WebMvcConfig(JwtAuthenticationInterceptor jwtAuthenticationInterceptor) {
        this.jwtAuthenticationInterceptor = jwtAuthenticationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns(
                        "/analyze",
                        "/recommend",
                        "/job-detail",
                        "/evaluate-answer",
                        "/question",
                        "/prepare",
                        "/agent",
                        "/api/agent/chat",
                        "/api/auth/me",
                        "/api/history",
                        "/api/history/**",
                        "/wrong-questions",
                        "/wrong-questions/**",
                        "/favorites",
                        "/favorites/**",
                        "/question-bank",
                        "/question-bank/**"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",
                        "https://jobpilot-ai.tuoqingy26222.workers.dev",
                        "https://jobpilot-d3gxgbzmn99394f21-1478330662.tcloudbaseapp.com"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .maxAge(3600);
    }
}
