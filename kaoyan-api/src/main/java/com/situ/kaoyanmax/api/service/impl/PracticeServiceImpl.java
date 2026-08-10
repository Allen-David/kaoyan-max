package com.situ.kaoyanmax.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.situ.kaoyanmax.api.mapper.AnswerRecordMapper;
import com.situ.kaoyanmax.api.mapper.OptionMapper;
import com.situ.kaoyanmax.api.mapper.QuestionMapper;
import com.situ.kaoyanmax.api.mapper.WrongQuestionMapper;
import com.situ.kaoyanmax.api.service.PracticeService;
import com.situ.kaoyanmax.api.service.QuestionService;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.PracticeSubmitDTO;
import com.situ.kaoyanmax.model.entity.AnswerRecord;
import com.situ.kaoyanmax.model.entity.Option;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.entity.WrongQuestion;
import com.situ.kaoyanmax.model.enums.QuestionType;
import com.situ.kaoyanmax.model.vo.PracticeStatsVO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import com.situ.kaoyanmax.model.vo.SubmitResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PracticeServiceImpl implements PracticeService {

    private final QuestionService questionService;
    private final QuestionMapper questionMapper;
    private final OptionMapper optionMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

    @Override
    public QuestionVO sequential(Long subjectId, Long chapterId, Integer offset) {
        int off = offset == null ? 0 : Math.max(offset, 0);
        Question question = questionService.getOne(new LambdaQueryWrapper<Question>()
                .eq(subjectId != null, Question::getSubjectId, subjectId)
                .eq(chapterId != null, Question::getChapterId, chapterId)
                .orderByAsc(Question::getId)
                .last("LIMIT " + off + ", 1"));
        if (question == null) {
            return null;
        }
        return questionService.toVO(question, true);
    }

    @Override
    public List<QuestionVO> random(Long subjectId, Long chapterId, Integer n) {
        int count = n == null ? 10 : Math.min(n, 50);
        List<Question> questions = questionMapper.selectRandom(subjectId, chapterId, count);
        return questions.stream()
                .map(q -> questionService.toVO(q, true))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubmitResultVO submit(PracticeSubmitDTO dto) {
        Question question = questionService.getById(dto.getQuestionId());
        if (question == null) {
            throw new BizException(ResultCode.QUESTION_NOT_EXIST);
        }
        List<Option> options = optionMapper.selectList(new LambdaQueryWrapper<Option>()
                .eq(Option::getQuestionId, question.getId())
                .orderByAsc(Option::getSortNo));

        QuestionType type = QuestionType.of(question.getType());
        Boolean correct = null;
        String correctAnswer = null;

        if (type == QuestionType.SINGLE || type == QuestionType.MULTI) {
            Set<String> correctIds = options.stream()
                    .filter(o -> Integer.valueOf(1).equals(o.getIsCorrect()))
                    .map(o -> String.valueOf(o.getId()))
                    .collect(Collectors.toSet());
            Set<String> userIds = parseAnswerIds(dto.getUserAnswer());
            correct = correctIds.equals(userIds);
            correctAnswer = correctIds.stream().sorted().collect(Collectors.joining(","));
        } else if (type == QuestionType.JUDGE) {
            correct = question.getAnswer() != null
                    && question.getAnswer().equalsIgnoreCase(dto.getUserAnswer().trim());
            correctAnswer = question.getAnswer();
        } else if (type == QuestionType.SHORT_ANSWER) {
            // 简答题不自动判分，返回参考答案供自评
            correct = null;
            correctAnswer = question.getAnswer();
        }

        // 写答题记录
        AnswerRecord record = new AnswerRecord();
        record.setUserId(UserContext.getUserId());
        record.setQuestionId(question.getId());
        record.setUserAnswer(dto.getUserAnswer());
        record.setIsCorrect(correct == null ? null : (correct ? 1 : 0));
        record.setAnswerTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        answerRecordMapper.insert(record);

        // 答错且客观题 → 收录错题本
        if (Boolean.FALSE.equals(correct)) {
            upsertWrongQuestion(question.getId(), UserContext.getUserId());
        }

        SubmitResultVO vo = new SubmitResultVO();
        vo.setCorrect(correct);
        vo.setCorrectAnswer(correctAnswer);
        vo.setAnalysis(question.getAnalysis());
        return vo;
    }

    @Override
    public PracticeStatsVO stats() {
        Long userId = UserContext.getUserId();
        Long total = answerRecordMapper.selectCount(new LambdaQueryWrapper<AnswerRecord>()
                .eq(AnswerRecord::getUserId, userId));
        Long correct = answerRecordMapper.selectCount(new LambdaQueryWrapper<AnswerRecord>()
                .eq(AnswerRecord::getUserId, userId)
                .eq(AnswerRecord::getIsCorrect, 1));
        Long wrong = wrongQuestionMapper.selectCount(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getStatus, 0));

        PracticeStatsVO vo = new PracticeStatsVO();
        vo.setTotalCount(total);
        vo.setCorrectCount(correct);
        vo.setCorrectRate(total == 0 ? 0.0 : Math.round(correct * 10000.0 / total) / 100.0);
        vo.setWrongCount(wrong);
        List<Map<String, Object>> subjectStats = questionMapper.selectSubjectStats(userId);
        vo.setSubjectStats(subjectStats);
        return vo;
    }

    private void upsertWrongQuestion(Long questionId, Long userId) {
        WrongQuestion exist = wrongQuestionMapper.selectOne(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getQuestionId, questionId));
        LocalDateTime now = LocalDateTime.now();
        if (exist == null) {
            WrongQuestion wq = new WrongQuestion();
            wq.setUserId(userId);
            wq.setQuestionId(questionId);
            wq.setWrongCount(1);
            wq.setLastWrongTime(now);
            wq.setStatus(0);
            wq.setCreateTime(now);
            wq.setUpdateTime(now);
            wrongQuestionMapper.insert(wq);
        } else {
            exist.setWrongCount(exist.getWrongCount() + 1);
            exist.setLastWrongTime(now);
            exist.setStatus(0);
            exist.setUpdateTime(now);
            wrongQuestionMapper.updateById(exist);
        }
    }

    private Set<String> parseAnswerIds(String answer) {
        if (answer == null || answer.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(answer.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
