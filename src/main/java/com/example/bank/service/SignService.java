package com.example.bank.service;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.example.bank.common.BusinessException;

import com.example.bank.redis.RedisKey;
import java.util.List;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SignService {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 签到
     */
    public void sign(Long userId) {
        LocalDate today =  LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMM");
        String key = RedisKey.signKey(userId, today.format(dtf));
        //获取日期偏移
        long offset = today.getDayOfMonth() - 1;
        Boolean old = stringRedisTemplate.opsForValue().setBit(key, offset, true);
        //判断是否签到
        if (Boolean.TRUE.equals(old)) {
            throw new BusinessException("今日已签到");
        }
    }

    /* 今日状态 */
    public boolean isSigned(Long userId) {
        LocalDate today =  LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMM");
        String key = RedisKey.signKey(userId, today.format(dtf));
        //获取日期偏移
        long offset = today.getDayOfMonth() - 1;
        //判断是否签到
        return stringRedisTemplate.opsForValue().getBit(key, offset) == true;
    }

    /* 获取本月签到天数 */
    public long getSignedCount(Long userId) {
        LocalDate today =  LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMM");
        String key = RedisKey.signKey(userId, today.format(dtf));
        return stringRedisTemplate.execute((RedisCallback<Long>) conn -> {
            return (Long) conn.execute("BITCOUNT", key.getBytes());
        });
    }

    /* 获取连续签到次数 */
    public long getContinuousCount(Long userId) {
        LocalDate today =  LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMM");
        String key = RedisKey.signKey(userId, today.format(dtf));
        int dayOfMonth = today.getDayOfMonth();
        List<Long> result = stringRedisTemplate.opsForValue().bitField(key, 
            BitFieldSubCommands.create().get((BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth))).valueAt(0)
        );
        if(result == null || result.isEmpty()) {
            return 0;
        }
        Long num = result.get(0);
        if(num == null || num == 0) {
            return 0;
        }
        int count = 0;
        while(true) {
            if((num & 1) == 0) {
                break;
            }
            count++;
            num >>= 1;
        }
        return count;
    }
}
