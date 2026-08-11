package com.example.bank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bank.common.Result;
import com.example.bank.entity.Question;
import com.example.bank.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.bank.common.UserContext;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    /**
     * 分页查询题目
     */
    @GetMapping
    public Result<Page<Question>> page(@RequestParam(required = false) Long moduleId,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        return Result.ok(questionService.pageByModule(moduleId, page, size));
    }

    @GetMapping("/{id}")
    public Result<Question> detail(@PathVariable Long id) {
        return Result.ok(questionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Question question) {
        UserContext.requireUserId();
        questionService.create(question);
        return Result.ok("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Question question) {
        UserContext.requireUserId();
        question.setId(id);
        questionService.update(question);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        UserContext.requireUserId();
        questionService.delete(id);
        return Result.ok("删除成功", null);
    }
}
