package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.history.DeleteHistoryResponse;
import com.ruan.jobagent.dto.history.HistoryDetailResponse;
import com.ruan.jobagent.dto.history.HistorySummaryResponse;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import com.ruan.jobagent.service.HistoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping(produces = "application/json;charset=UTF-8")
    public List<HistorySummaryResponse> getList(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return historyService.getList(userId);
    }

    @GetMapping(value = "/{id}", produces = "application/json;charset=UTF-8")
    public HistoryDetailResponse getDetail(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id) {
        return historyService.getDetail(userId, id);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json;charset=UTF-8")
    public DeleteHistoryResponse delete(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id) {
        return historyService.delete(userId, id);
    }
}
