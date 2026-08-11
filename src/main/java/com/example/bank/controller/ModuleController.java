package com.example.bank.controller;

import com.example.bank.common.Result;
import com.example.bank.entity.Module;
import com.example.bank.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @GetMapping
    public Result<List<Module>> list() {
        return Result.ok(moduleService.list());
    }
}
