package com.example.bank.dto;

import com.example.bank.entity.Question;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.util.Map;

/**
 * 刷题时返回的题目：隐藏答案与解析，防止泄露
 */
@Data
public class QuizQuestionVO {

    private Long id;
    private Long moduleId;
    private String moduleName;
    /** 1单选 2判断 3多选 */
    private Integer type;
    private String stem;
    /** 选项 Map，判断题为 null */
    private Map<String, String> options;
    private Integer difficulty;

    public static QuizQuestionVO from(Question q, String moduleName) {
        QuizQuestionVO vo = new QuizQuestionVO();
        vo.setId(q.getId());
        vo.setModuleId(q.getModuleId());
        vo.setModuleName(moduleName);
        vo.setType(q.getType());
        vo.setStem(q.getStem());
        vo.setOptions(parseOptions(q.getOptions()));
        vo.setDifficulty(q.getDifficulty());
        return vo;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> parseOptions(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return new ObjectMapper().readValue(json, new TypeReference<Map<String, String>>() {
            });
        } catch (Exception e) {
            return null;
        }
    }
}
