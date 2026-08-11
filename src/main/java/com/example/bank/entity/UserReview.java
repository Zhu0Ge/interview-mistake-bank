package com.example.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户-题目 复习状态（SM-2 遗忘曲线）
 */
@Data
@TableName("t_user_review")
public class UserReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long questionId;

    /** 连续答对次数 */
    private Integer repetitions;

    /** 难度系数 EF，最小 1.3 */
    private Double easeFactor;

    /** 距下次复习的天数 */
    private Integer intervalDays;

    /** 下次复习日期 */
    private LocalDate dueDate;

    private LocalDateTime lastReviewedAt;

    /** 累计答错次数 */
    private Integer wrongCount;

    /** 累计答对次数 */
    private Integer correctCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
