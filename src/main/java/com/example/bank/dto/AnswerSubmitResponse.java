package com.example.bank.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnswerSubmitResponse {

    /** 是否答对 */
    private Boolean correct;
    /** 正确答案 */
    private String correctAnswer;
    /** 答案解析 */
    private String analysis;
    /** 当前题目连续答对次数（复习进度） */
    private Integer repetitions;
    /** 下次复习日期 */
    private String nextReviewDate;
}
