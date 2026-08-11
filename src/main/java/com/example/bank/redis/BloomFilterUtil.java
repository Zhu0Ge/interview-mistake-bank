package com.example.bank.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 基于 Redis 位数组实现的布隆过滤器
 *
 * 原理：
 *   布隆过滤器 = 一个 m 位的位数组 + k 个哈希函数
 *   添加元素：用 k 个哈希函数算出 k 个位置，全部置 1
 *   查询元素：用 k 个哈希函数算出 k 个位置，只要有一个位置是 0 → 一定不存在
 *              全部位置都是 1    → 可能存在（有误判：别的元素可能把这 k 位都置 1 了）
 *
 * 本实现：
 *   直接用 Redis 的 SETBIT/GETBIT 把位数组存在 Redis 中（key = bloom:xxx）
 *   哈希函数采用"双重哈希"技巧：index_i = (h1 + i * h2) % m
 *   （一个元素只需要两个哈希种子 h1/h2，就能推导出 k 个独立哈希，节省计算）
 *
 * 参数选择（理论公式）：
 *   位数组长度 m ≈ - n * ln(p) / (ln2)^2      n=元素数量，p=可接受的误判率
 *   哈希函数个数 k ≈ (m / n) * ln2
 *   本项目题目量级小，固定 m = 1<<20（约 128KB）、k = 5，误判率远低于 1%
 */
@Component
public class BloomFilterUtil {

    /** 位数组长度：1 << 20 = 1,048,576 位 */
    private static final long BIT_SIZE = 1L << 20;

    /** 哈希函数个数 */
    private static final int HASH_FUNCTIONS = 5;

    private final StringRedisTemplate redisTemplate;

    public BloomFilterUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 向布隆过滤器添加一个元素
     */
    public void add(String key, String value) {
        long h1 = hash1(value);
        long h2 = hash2(value);
        for (int i = 0; i < HASH_FUNCTIONS; i++) {
            long index = Math.floorMod(h1 + i * h2, BIT_SIZE);
            redisTemplate.opsForValue().setBit(key, index, true);
        }
    }

    /**
     * 判断元素是否可能存在
     *
     * @return true = 可能存在（可能误判）；false = 一定不存在
     */
    public boolean mightContain(String key, String value) {
        long h1 = hash1(value);
        long h2 = hash2(value);
        for (int i = 0; i < HASH_FUNCTIONS; i++) {
            long index = Math.floorMod(h1 + i * h2, BIT_SIZE);
            Boolean bit = redisTemplate.opsForValue().getBit(key, index);
            if (bit == null || !bit) {
                // 任何一个位是 0，说明该元素从未被添加过 → 一定不存在
                return false;
            }
        }
        return true;
    }

    /**
     * 清除整个布隆过滤器（重建时用）
     */
    public void clear(String key) {
        redisTemplate.delete(key);
    }

    // ---------------- 哈希函数 ----------------
    // 用 String.hashCode() 作为种子，再套一个 32 位混合函数，降低碰撞
    // hash1 / hash2 是互相独立的两个哈希，配合双重哈希生成 k 个哈希

    private long hash1(String value) {
        int h = value.hashCode();
        h ^= h >>> 16;
        return h & 0x7FFFFFFFL;
    }

    private long hash2(String value) {
        int h = value.hashCode();
        h = (int) ((h ^ 0x5DEECE66DL) ^ (h >>> 15));
        h ^= h >>> 13;
        return h & 0x7FFFFFFFL;
    }
}
