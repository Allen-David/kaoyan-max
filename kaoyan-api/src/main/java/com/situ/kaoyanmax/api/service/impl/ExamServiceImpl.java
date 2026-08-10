package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.situ.kaoyanmax.api.mapper.ExamAnswerMapper;
import com.situ.kaoyanmax.api.mapper.ExamPaperMapper;
import com.situ.kaoyanmax.api.mapper.ExamQuestionMapper;
import com.situ.kaoyanmax.api.mapper.ExamRecordMapper;
import com.situ.kaoyanmax.api.mapper.OptionMapper;
import com.situ.kaoyanmax.api.service.ExamService;
import com.situ.kaoyanmax.api.service.QuestionService;
import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.ExamPaperDTO;
import com.situ.kaoyanmax.model.dto.SubmitExamDTO;
import com.situ.kaoyanmax.model.entity.ExamAnswer;
import com.situ.kaoyanmax.model.entity.ExamPaper;
import com.situ.kaoyanmax.model.entity.ExamQuestion;
import com.situ.kaoyanmax.model.entity.ExamRecord;
import com.situ.kaoyanmax.model.entity.Option;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.enums.QuestionType;
import com.situ.kaoyanmax.model.vo.ExamPaperVO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import com.situ.kaoyanmax.model.vo.RankVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 模拟考试服务实现
 */
@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamPaperMapper examPaperMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final ExamAnswerMapper examAnswerMapper;
    private final QuestionService questionService;
    private final OptionMapper optionMapper;
    private final UserService userService;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public PageResult<ExamPaper> page(PageQuery query) {
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<ExamPaper>()
                .eq(ExamPaper::getStatus, 1)
                .orderByDesc(ExamPaper::getCreateTime);
        Page<ExamPaper> page = new Page<>(query.getPage(), query.getSize());
        IPage<ExamPaper> result = examPaperMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public ExamPaperVO detail(Long paperId) {
        ExamPaper paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new BizException(ResultCode.EXAM_NOT_EXIST);
        }
        ExamPaperVO vo = new ExamPaperVO();
        BeanUtil.copyProperties(paper, vo);
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getPaperId, paperId)
                        .orderByAsc(ExamQuestion::getSortNo));
        List<QuestionVO> questions = new ArrayList<>();
        for (ExamQuestion eq : examQuestions) {
            Question q = questionService.getById(eq.getQuestionId());
            if (q != null) {
                questions.add(questionService.toVO(q, true));
            }
        }
        vo.setQuestions(questions);
        return vo;
    }

    @Override
    public Long start(Long paperId) {
        ExamPaper paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new BizException(ResultCode.EXAM_NOT_EXIST);
        }
        if (paper.getStatus() == null || paper.getStatus() != 1) {
            throw new BizException(ResultCode.EXAM_NOT_STARTED);
        }
        ExamRecord record = new ExamRecord();
        record.setUserId(UserContext.getUserId());
        record.setPaperId(paperId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(0);
        examRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submit(SubmitExamDTO dto) {
        Long recordId = dto.getRecordId();
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(ResultCode.EXAM_NOT_EXIST);
        }
        if (record.getStatus() != null && record.getStatus() != 0) {
            throw new BizException(ResultCode.EXAM_ENDED);
        }
        Long paperId = record.getPaperId();
        Long userId = record.getUserId();

        // 题目分值映射：questionId -> ExamQuestion
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getPaperId, paperId));
        Map<Long, ExamQuestion> questionScoreMap = examQuestions.stream()
                .collect(Collectors.toMap(ExamQuestion::getQuestionId, eq -> eq, (a, b) -> a));

        int totalScore = 0;
        List<SubmitExamDTO.AnswerDTO> answers = dto.getAnswers();
        if (answers != null) {
            for (SubmitExamDTO.AnswerDTO answer : answers) {
                Long questionId = answer.getQuestionId();
                String userAnswer = answer.getUserAnswer();
                Question question = questionService.getById(questionId);
                ExamQuestion eq = questionScoreMap.get(questionId);
                int fullScore = (eq != null && eq.getScore() != null) ? eq.getScore() : 0;
                QuestionType type = QuestionType.of(question != null ? question.getType() : null);

                int awarded = 0;
                Integer isCorrect = null;
                if (type != null && type != QuestionType.SHORT_ANSWER) {
                    awarded = judgeObjective(question, userAnswer, fullScore);
                    isCorrect = awarded > 0 ? 1 : 0;
                }

                ExamAnswer examAnswer = new ExamAnswer();
                examAnswer.setRecordId(recordId);
                examAnswer.setQuestionId(questionId);
                examAnswer.setUserAnswer(userAnswer);
                examAnswer.setIsCorrect(isCorrect);
                examAnswer.setScore(awarded);
                examAnswerMapper.insert(examAnswer);

                totalScore += awarded;
            }
        }

        // 更新考试记录
        record.setStatus(1);
        record.setScore(totalScore);
        record.setSubmitTime(LocalDateTime.now());
        examRecordMapper.updateById(record);

        // 写入排行榜 Redis ZSet
        String rankKey = "exam:rank:" + paperId;
        stringRedisTemplate.opsForZSet().add(rankKey, String.valueOf(userId), totalScore);

        // 组装返回结果
        ExamPaper paper = examPaperMapper.selectById(paperId);
        int paperTotalScore = (paper != null && paper.getTotalScore() != null) ? paper.getTotalScore() : 0;
        int passScore = (paper != null && paper.getPassScore() != null) ? paper.getPassScore() : 0;
        boolean pass = totalScore >= passScore;

        Map<String, Object> result = new HashMap<>();
        result.put("score", totalScore);
        result.put("totalScore", paperTotalScore);
        result.put("pass", pass);
        result.put("recordId", recordId);
        return result;
    }

    @Override
    public List<RankVO> rank(Long paperId) {
        String rankKey = "exam:rank:" + paperId;
        Set<ZSetOperations.TypedTuple<String>> tuples =
                stringRedisTemplate.opsForZSet().reverseRangeWithScores(rankKey, 0, 99);
        List<RankVO> list = new ArrayList<>();
        if (tuples == null) {
            return list;
        }
        long rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String value = tuple.getValue();
            if (value == null) {
                continue;
            }
            Long userId = Long.valueOf(value);
            double score = tuple.getScore();
            RankVO vo = new RankVO();
            vo.setRank(rank++);
            vo.setUserId(userId);
            vo.setScore((int) Math.round(score));
            User user = userService.getById(userId);
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
            }
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPaper(ExamPaperDTO dto) {
        ExamPaper paper = new ExamPaper();
        BeanUtil.copyProperties(dto, paper);
        paper.setStatus(0);
        if (paper.getType() == null) {
            paper.setType(1);
        }
        examPaperMapper.insert(paper);
        Long paperId = paper.getId();

        List<ExamPaperDTO.PaperQuestionDTO> questions = dto.getQuestions();
        if (questions != null) {
            for (int i = 0; i < questions.size(); i++) {
                ExamPaperDTO.PaperQuestionDTO pq = questions.get(i);
                ExamQuestion eq = new ExamQuestion();
                eq.setPaperId(paperId);
                eq.setQuestionId(pq.getQuestionId());
                eq.setScore(pq.getScore());
                eq.setSortNo(i + 1);
                examQuestionMapper.insert(eq);
            }
        }
        return paperId;
    }

    @Override
    public void publishPaper(Long paperId) {
        ExamPaper paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new BizException(ResultCode.EXAM_NOT_EXIST);
        }
        paper.setStatus(1);
        examPaperMapper.updateById(paper);
    }

    /**
     * 客观题判分（单选/多选比对正确选项 id 集合，判断题比对 answer）
     *
     * @return 该题得分（正确返回满分，否则 0）
     */
    private int judgeObjective(Question question, String userAnswer, int fullScore) {
        if (question == null || userAnswer == null) {
            return 0;
        }
        QuestionType type = QuestionType.of(question.getType());
        if (type == QuestionType.SINGLE || type == QuestionType.MULTI) {
            List<Option> options = optionMapper.selectList(new LambdaQueryWrapper<Option>()
                    .eq(Option::getQuestionId, question.getId())
                    .eq(Option::getIsCorrect, 1));
            Set<String> correct = options.stream()
                    .map(o -> String.valueOf(o.getId()))
                    .collect(Collectors.toSet());
            Set<String> userSet = Arrays.stream(userAnswer.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            return correct.equals(userSet) ? fullScore : 0;
        }
        if (type == QuestionType.JUDGE) {
            String answer = question.getAnswer();
            return (answer != null && answer.equalsIgnoreCase(userAnswer.trim())) ? fullScore : 0;
        }
        return 0;
    }
}
