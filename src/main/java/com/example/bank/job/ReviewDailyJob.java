package com.example.bank.job;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.quartz.JobExecutionContext;

import com.example.bank.mapper.UserMapper;
import com.example.bank.redis.RedisKey;
import com.example.bank.entity.User;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReviewDailyJob extends QuartzJobBean{

    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        List<User> users = userMapper.selectList(null);
        log.info("【复习定时任务】开始,共{}个用户", users.size());
        for(User user : users){
            Long userId = user.getId();
            //拉取已到期题目
            Set<String> dueIds = stringRedisTemplate.opsForZSet()
            .rangeByScore(RedisKey.reviewQueue(userId), 0, System.currentTimeMillis());

            if(dueIds == null || dueIds.isEmpty()){
                continue;
            }
            //写入今日复习列表
            stringRedisTemplate.opsForSet()
            .add(RedisKey.reviewToday(userId), dueIds.toArray(new String[0]));

            log.info("【复习定时任务】用户{}今日复习列表已更新,共{}个题目", userId, dueIds.size());
        }
    }
}
