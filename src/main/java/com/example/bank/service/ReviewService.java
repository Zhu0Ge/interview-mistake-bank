package com.example.bank.service;


import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.StringRedisTemplate;

import com.example.bank.mapper.UserReviewMapper;
import com.example.bank.mapper.QuestionMapper;
import com.example.bank.redis.RedisKey;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bank.dto.QuizQuestionVO;
import com.example.bank.entity.Question;
import com.example.bank.entity.UserReview;
import com.example.bank.entity.Module;



import lombok.RequiredArgsConstructor;
import java.util.ArrayList;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class ReviewService {

    private final UserReviewMapper userReviewMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final QuestionMapper questionMapper;
    private final ModuleService moduleService;

    public void schedule(Long userId, Long questionId, boolean correct) {
        // 1、从数据库查询用户复习记录
        LambdaQueryWrapper<UserReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserReview::getUserId, userId);
        wrapper.eq(UserReview::getQuestionId, questionId);
        
        UserReview review = userReviewMapper.selectOne(wrapper, true);
        if (review == null) {
            // 未复习过题目，新建复习状态
            review = new UserReview();
            review.setUserId(userId);
            review.setQuestionId(questionId);
            review.setRepetitions(0);
            review.setEaseFactor(2.5);
            review.setIntervalDays(0);
            review.setDueDate(LocalDate.now());
            userReviewMapper.insert(review);
        }
        //2、SM-2计算
        int rep = review.getRepetitions();
        double oldEf = review.getEaseFactor();
        int q = correct ? 5 :1;
        double ef = Math.max(1.3, oldEf + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)));
        int interval;
        if(correct) {
            rep++;
            if(rep == 1) interval = 1;
            else if(rep == 2) interval = 6;
            else interval = (int) Math.round(review.getIntervalDays() * oldEf);
        } else {
            rep = 0;
            interval = 1;
        }
        review.setRepetitions(rep);
        review.setEaseFactor(ef);
        review.setIntervalDays(interval);
        review.setDueDate(LocalDate.now().plusDays(interval));
        review.setLastReviewedAt(LocalDateTime.now());
        // 累计答对/答错次数（显式判空，避免三元表达式拆箱 null 导致 NPE）
        if (correct) {
            review.setCorrectCount(review.getCorrectCount() == null ? 1 : review.getCorrectCount() + 1);
        } else {
            review.setWrongCount(review.getWrongCount() == null ? 1 : review.getWrongCount() + 1);
        }

        userReviewMapper.insertOrUpdate(review);

        // ④ 写入延迟队列：ZADD review:queue:{userId}  (member=questionId, score=到期时间戳)
        long dueTs = review.getDueDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        stringRedisTemplate.opsForZSet().add(RedisKey.reviewQueue(userId), String.valueOf(questionId), dueTs);
        //    注意：member 相同会自动覆盖 score（同题反复作答只保留最新到期时间）

        // ⑤ 从今日复习列表移除（这道题今天已经复习过了）
        stringRedisTemplate.opsForSet().remove(RedisKey.reviewToday(userId), String.valueOf(questionId));
    }


    public List<QuizQuestionVO> todayQuestions(Long userId) {
        String todayKey = RedisKey.reviewToday(userId);
        //1、读今日复习列表
        Set<String> ids = stringRedisTemplate.opsForSet().members(todayKey);
        if(ids == null || ids.isEmpty()) {
            // 2、为空：从延迟队列 ZSet 拉已到期题目（score <= 当前毫秒时间戳）
            ids = stringRedisTemplate.opsForZSet().rangeByScore(RedisKey.reviewQueue(userId), 0, System.currentTimeMillis());
            if(ids == null || ids.isEmpty()) {
                return new ArrayList<>();
            }
            stringRedisTemplate.opsForSet().add(todayKey, ids.toArray(new String[0]));
        }
        return ids.stream()
        .map(Long::valueOf)
        .map(questionMapper::selectById)
        .filter(Objects::nonNull)
        .map(q -> QuizQuestionVO.from(q, moduleName(q)))
        .collect(Collectors.toList());
    }

    /** 查模块名，逻辑与 QuizService 保持一致 */
    private String moduleName(Question q) {
        return moduleService.list().stream()
            .filter(m -> m.getId().equals(q.getModuleId()))
            .map(Module::getName)
            .findFirst().orElse("");
    }
}

