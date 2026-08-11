package com.example.bank.controller;

import com.example.bank.common.Result;
import com.example.bank.dto.AnswerSubmitRequest;
import com.example.bank.dto.AnswerSubmitResponse;
import com.example.bank.dto.QuizQuestionVO;
import com.example.bank.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    /**
     * 随机出一道题（不返回答案）
     */
    @GetMapping("/random")
    public Result<QuizQuestionVO> random(@RequestParam Long moduleId) {
        return Result.ok(quizService.randomQuestion(moduleId));
    }

    /**
     * 提交答案，返回判定结果与解析
     */
    @PostMapping("/submit")
    public Result<AnswerSubmitResponse> submit(@Valid @RequestBody AnswerSubmitRequest request) {
        return Result.ok(quizService.submit(request));
    }
}
