package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.favorite.CreateFavoriteQuestionRequest;
import com.ruan.jobagent.dto.favorite.DeleteFavoriteQuestionResponse;
import com.ruan.jobagent.dto.favorite.FavoriteQuestionResponse;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import com.ruan.jobagent.service.FavoriteQuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/favorites")
public class FavoriteQuestionController {

    private final FavoriteQuestionService favoriteQuestionService;

    public FavoriteQuestionController(FavoriteQuestionService favoriteQuestionService) {
        this.favoriteQuestionService = favoriteQuestionService;
    }

    @PostMapping(produces = "application/json;charset=UTF-8")
    public FavoriteQuestionResponse add(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody CreateFavoriteQuestionRequest request) {
        return favoriteQuestionService.add(userId, request);
    }

    @GetMapping(produces = "application/json;charset=UTF-8")
    public List<FavoriteQuestionResponse> getList(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return favoriteQuestionService.getList(userId);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json;charset=UTF-8")
    public DeleteFavoriteQuestionResponse delete(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id) {
        return favoriteQuestionService.delete(userId, id);
    }
}
