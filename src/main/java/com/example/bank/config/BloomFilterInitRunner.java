package com.example.bank.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import com.example.bank.redis.BloomFilterUtil;
import com.example.bank.redis.RedisKey;
import com.example.bank.mapper.QuestionMapper;
import org.springframework.util.CollectionUtils;
import java.util.List;



@Component
@RequiredArgsConstructor
public class BloomFilterInitRunner implements ApplicationRunner {

    private final BloomFilterUtil bloomFilterUtil;
    private final QuestionMapper questionMapper;

    @Override
    public void run(ApplicationArguments args) {
        // 初始化布隆过滤器
        List<Long> allIdList = questionMapper.selectIds();
        if (CollectionUtils.isEmpty(allIdList)) {
            return;
        }
        for(Long id : allIdList) {
            bloomFilterUtil.add(RedisKey.QUESTION_BLOOM, String.valueOf(id));
        }
    }

}
