package com.example.bank.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.bank.service.SignService;
import com.example.bank.common.Result;
import com.example.bank.common.UserContext;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/sign")
@RequiredArgsConstructor
public class SignController {
    private final SignService signService;

    /**
     * 签到
     */
    @PostMapping()
    public Result<Void> sign() {
        signService.sign(UserContext.requireUserId());
        return Result.ok("签到成功",null);
    }

    /**
     * 今日状态
     */
    @GetMapping("/today")    
    public Result<Boolean> isSigned() {
        return Result.ok(signService.isSigned(UserContext.requireUserId()));
    }

    /* 获取本月签到天数 */
    @GetMapping("/count")
    public Result<Long> getSignedCount() {
        return Result.ok(signService.getSignedCount(UserContext.requireUserId()));
    }

    /* 获取连续签到次数 */
    @GetMapping("/continuous")
    public Result<Long> getContinuousCount() {
        return Result.ok(signService.getContinuousCount(UserContext.requireUserId()));
    }

}
