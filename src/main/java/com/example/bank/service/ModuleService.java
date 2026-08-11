package com.example.bank.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bank.entity.Module;
import com.example.bank.entity.Question;
import com.example.bank.mapper.ModuleMapper;
import com.example.bank.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleMapper moduleMapper;
    private final QuestionMapper questionMapper;

    /**
     * 查询全部模块，并附带每个模块的题目数量
     */
    public List<Module> list() {
        return moduleMapper.selectList(
                new LambdaQueryWrapper<Module>().orderByAsc(Module::getSort));
    }

    /**
     * 统计指定模块的题目数量
     */
    public long countQuestions(Long moduleId) {
        return questionMapper.selectCount(
                new LambdaQueryWrapper<Question>().eq(Question::getModuleId, moduleId));
    }
}
