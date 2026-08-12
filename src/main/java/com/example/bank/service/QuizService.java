package com.example.bank.service;

import com.example.bank.common.BusinessException;
import com.example.bank.common.UserContext;
import com.example.bank.dto.AnswerSubmitRequest;
import com.example.bank.dto.AnswerSubmitResponse;
import com.example.bank.dto.QuizQuestionVO;
import com.example.bank.entity.AnswerRecord;
import com.example.bank.entity.Question;
import com.example.bank.mapper.AnswerRecordMapper;
import com.example.bank.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuestionMapper questionMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final ModuleService moduleService;
    private final ReviewService reviewService;

    /**
     * 随机取题：优先取没答过的，答完了则随机重复
     */
    public QuizQuestionVO randomQuestion(Long moduleId) {
        if (moduleId == null) {
            throw new BusinessException(400, "请先选择模块");
        }
        Long userId = UserContext.getUserId();
        Question question;
        if(userId != null) {
            question = questionMapper.selectRandomUnanswered(moduleId, userId);
            if (question == null) {
                question = questionMapper.selectRandom(moduleId);
            }
        } else {
            question = questionMapper.selectRandom(moduleId);
        }
        
        if (question == null) {
            throw new BusinessException(400, "该模块暂无题目");
        }
        Long qModuleId = question.getModuleId();
        String moduleName = moduleService.list().stream()
                .filter(m -> m.getId().equals(qModuleId))
                .map(m -> m.getName())
                .findFirst().orElse("");
        return QuizQuestionVO.from(question, moduleName);
    }

    /**
     * 提交答案并记录答题记录
     */
    public AnswerSubmitResponse submit(AnswerSubmitRequest request) {
        Question question = questionMapper.selectById(request.getQuestionId());
        if (question == null) {
            throw new BusinessException(400, "题目不存在");
        }
        Long userId = UserContext.getUserId();
        String userAnswer = normalize(request.getUserAnswer());
        boolean correct = userAnswer.equals(normalize(question.getAnswer()));

        if(userId != null) {
            AnswerRecord record = new AnswerRecord();
            record.setUserId(userId);
            record.setQuestionId(question.getId());
            record.setUserAnswer(userAnswer);
            record.setIsCorrect(correct ? 1 : 0);
            record.setAnsweredAt(LocalDateTime.now());
            answerRecordMapper.insert(record);
            reviewService.schedule(userId, question.getId(), correct);
        }
        

        return AnswerSubmitResponse.builder()
                .correct(correct)
                .correctAnswer(question.getAnswer())
                .analysis(question.getAnalysis())
                .build();
    }

    /**
     * 答案规范化：去空格、转大写、多选排序（A/B/C/D 乱序不影响判定）
     */
    private String normalize(String answer) {
        if (answer == null) {
            return "";
        }
        return Arrays.stream(answer.trim().toUpperCase().split(""))
                .sorted()
                .collect(Collectors.joining());
    }
}
