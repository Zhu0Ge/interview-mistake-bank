package com.example.bank.redis;

/**
 * Redis Key 统一管理：避免 key 散落在代码里，方便维护与排查
 */
public class RedisKey {

    /** 题目详情缓存 key，如 cache:question:1 */
    public static final String QUESTION_CACHE_PREFIX = "cache:question:";

    /** 题目 id 布隆过滤器 key */
    public static final String QUESTION_BLOOM = "bloom:question";

    /** 缓存空值占位标记 */
    public static final String EMPTY_MARKER = "empty";

    /** 签到 BitMap key 前缀，完整 key 形如 sign:1:202608 */
    public static final String SIGN_PREFIX = "sign:";

    private RedisKey() {
    }

    public static String questionCache(Long questionId) {
        return QUESTION_CACHE_PREFIX + questionId;
    }

    /** 签到 key：sign:{userId}:{yyyyMM} */
    public static String signKey(Long userId, String yyyyMM) {
        return SIGN_PREFIX + userId + ":" + yyyyMM;
    }
}
