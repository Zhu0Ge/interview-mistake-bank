package com.example.bank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bank.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;



@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 随机取一道该用户还没答过的题目
     */
    @Select("SELECT * FROM t_question " +
            "WHERE module_id = #{moduleId} AND deleted = 0 " +
            "AND id NOT IN (SELECT question_id FROM t_answer_record WHERE user_id = #{userId}) " +
            "ORDER BY RAND() LIMIT 1")
    Question selectRandomUnanswered(@Param("moduleId") Long moduleId, @Param("userId") Long userId);

    /**
     * 随机取一道题目（不排除已答过的）
     */
    @Select("SELECT * FROM t_question WHERE module_id = #{moduleId} AND deleted = 0 ORDER BY RAND() LIMIT 1")
    Question selectRandom(@Param("moduleId") Long moduleId);

    /**
     * 初始化布隆过滤器
     */
    @Select("SELECT id FROM t_question WHERE deleted = 0")
    List<Long> selectIds();
}
