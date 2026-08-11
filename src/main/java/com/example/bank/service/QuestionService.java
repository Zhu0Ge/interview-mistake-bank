package com.example.bank.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bank.common.BusinessException;
import com.example.bank.entity.Question;
import com.example.bank.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionMapper questionMapper;

    /**
     * 按模块分页查询题目
     */
    public Page<Question> pageByModule(Long moduleId, long page, long size) {
        return questionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Question>()
                        .eq(moduleId != null, Question::getModuleId, moduleId)
                        .orderByDesc(Question::getId));
    }

    public Question getById(Long id) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException(400, "题目不存在");
        }
        return question;
    }

    public void create(Question question) {
        if (question.getModuleId() == null || question.getStem() == null || question.getAnswer() == null) {
            throw new BusinessException(400, "模块、题干、答案不能为空");
        }
        question.setId(null);
        questionMapper.insert(question);
    }

    public void update(Question question) {
        if (question.getId() == null) {
            throw new BusinessException(400, "题目ID不能为空");
        }
        questionMapper.updateById(question);
    }

    public void delete(Long id) {
        questionMapper.deleteById(id);
    }

    public List<Question> listByModule(Long moduleId) {
        return questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getModuleId, moduleId)
                        .orderByDesc(Question::getId));
    }
}
