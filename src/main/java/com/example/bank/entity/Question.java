package com.example.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long moduleId;

    /** 题型：1单选 2判断 3多选 */
    private Integer type;

    /** 题干 */
    private String stem;

    /** 选项 JSON，判断题为 null */
    private String options;

    /** 正确答案 */
    private String answer;

    /** 答案解析 */
    private String analysis;

    /** 难度：1简单 2中等 3困难 */
    private Integer difficulty;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
