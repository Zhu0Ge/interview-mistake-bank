package com.example.bank.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bank.common.BusinessException;
import com.example.bank.entity.Question;
import com.example.bank.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import com.example.bank.redis.BloomFilterUtil;
import com.example.bank.redis.RedisKey;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionMapper questionMapper;

    private final RedisTemplate<String, Object> redisTemplate;

    private final BloomFilterUtil bloomFilterUtil;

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
        // //直接查库，不使用缓存
        // Question question = questionMapper.selectById(id);

        //1、先查布隆过滤器
        if (!bloomFilterUtil.mightContain(RedisKey.QUESTION_BLOOM, String.valueOf(id))) {
            throw new BusinessException(404, "题目不存在");
        }

        //2、再查缓存
        String key = RedisKey.questionCache(id);
        Object cached = redisTemplate.opsForValue().get(key);

        //2.1、缓存未命中
        if (cached == null) {
            //2.1.1、查数据库
            Question question = questionMapper.selectById(id);
            //2.1.2、数据库也没有
            if (question == null) {
                redisTemplate.opsForValue().set(key, RedisKey.EMPTY_MARKER, 5, TimeUnit.MINUTES);
                throw new BusinessException(404, "题目不存在");
            }
            //2.1.3、数据库有，缓存
            redisTemplate.opsForValue().set(key, question, 30, TimeUnit.MINUTES);
            return question;
        }
        //2.2、缓存命中，但是是空值占位
        if (RedisKey.EMPTY_MARKER.equals(cached)) {
            throw new BusinessException(404, "题目不存在");
        }
        //2.3、缓存命中，且是正常值
        return (Question) cached;
    }

    public void create(Question question) {
        if (question.getModuleId() == null || question.getStem() == null || question.getAnswer() == null) {
            throw new BusinessException(400, "模块、题干、答案不能为空");
        }
        question.setId(null);
        questionMapper.insert(question);
        //新增数据加到布隆过滤器
        bloomFilterUtil.add(RedisKey.QUESTION_BLOOM, String.valueOf(question.getId()));
    }

    public void update(Question question) {
        if (question.getId() == null) {
            throw new BusinessException(400, "题目ID不能为空");
        }
        questionMapper.updateById(question);
        //更新数据，删除缓存
        redisTemplate.delete(RedisKey.questionCache(question.getId()));
    }

    public void delete(Long id) {
        questionMapper.deleteById(id);
        //删除数据，删除缓存
        redisTemplate.delete(RedisKey.questionCache(id));
    }

    public List<Question> listByModule(Long moduleId) {
        return questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getModuleId, moduleId)
                        .orderByDesc(Question::getId));
    }
}
