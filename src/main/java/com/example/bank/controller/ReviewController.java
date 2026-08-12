package com.example.bank.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

import com.example.bank.common.UserContext;
import com.example.bank.dto.QuizQuestionVO;
import com.example.bank.service.ReviewService;
import com.example.bank.common.Result;


@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

        /** 今日复习列表（需登录，游客 401） */
    @GetMapping("/today")
    public Result<List<QuizQuestionVO>> today() {
        return Result.ok(reviewService.todayQuestions(UserContext.requireUserId()));
    }

}
