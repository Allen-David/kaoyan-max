package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.OptionMapper;
import com.situ.kaoyanmax.api.mapper.QuestionMapper;
import com.situ.kaoyanmax.api.service.QuestionService;
import com.situ.kaoyanmax.common.constant.RedisConstants;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.OptionDTO;
import com.situ.kaoyanmax.model.dto.QuestionDTO;
import com.situ.kaoyanmax.model.dto.QuestionQueryDTO;
import com.situ.kaoyanmax.model.entity.Option;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.vo.OptionVO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final OptionMapper optionMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResult<QuestionVO> page(QuestionQueryDTO query) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<Question>()
                .eq(query.getSubjectId() != null, Question::getSubjectId, query.getSubjectId())
                .eq(query.getChapterId() != null, Question::getChapterId, query.getChapterId())
                .eq(query.getType() != null, Question::getType, query.getType())
                .eq(query.getDifficulty() != null, Question::getDifficulty, query.getDifficulty())
                .eq(query.getYear() != null, Question::getYear, query.getYear())
                .like(StringUtils.hasText(query.getKeyword()), Question::getContent, query.getKeyword())
                .orderByDesc(Question::getCreateTime);
        Page<Question> page = new Page<>(query.getPage(), query.getSize());
        IPage<Question> result = page(page, wrapper);

        List<QuestionVO> records = result.getRecords().stream()
                .map(q -> toVO(q, false))
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public QuestionVO detail(Long id) {
        // Cache Aside：单题详情缓存，防缓存穿透用空值占位
        String key = RedisConstants.QUESTION_DETAIL_PREFIX + id;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof QuestionVO vo) {
            return vo;
        }
        Question question = getById(id);
        if (question == null) {
            redisTemplate.opsForValue().set(key, "NULL", Duration.ofMinutes(2));
            throw new BizException(ResultCode.QUESTION_NOT_EXIST);
        }
        QuestionVO vo = toVO(question, true);
        redisTemplate.opsForValue().set(key, vo, Duration.ofSeconds(RedisConstants.QUESTION_DETAIL_TTL));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(QuestionDTO dto) {
        Question question = new Question();
        BeanUtil.copyProperties(dto, question);
        if (question.getDifficulty() == null) {
            question.setDifficulty(3);
        }
        save(question);
        saveOptions(question.getId(), dto.getOptions());
        return question.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, QuestionDTO dto) {
        Question exists = getById(id);
        if (exists == null) {
            throw new BizException(ResultCode.QUESTION_NOT_EXIST);
        }
        Question question = new Question();
        BeanUtil.copyProperties(dto, question);
        question.setId(id);
        updateById(question);
        // 重新维护选项：先删后插
        optionMapper.delete(new LambdaQueryWrapper<Option>().eq(Option::getQuestionId, id));
        saveOptions(id, dto.getOptions());
        evictQuestionCache(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BizException(ResultCode.QUESTION_NOT_EXIST);
        }
        removeById(id);
        optionMapper.delete(new LambdaQueryWrapper<Option>().eq(Option::getQuestionId, id));
        evictQuestionCache(id);
    }

    @Override
    public QuestionVO toVO(Question question, boolean withOptions) {
        QuestionVO vo = new QuestionVO();
        BeanUtil.copyProperties(question, vo);
        if (withOptions) {
            List<Option> options = optionMapper.selectList(new LambdaQueryWrapper<Option>()
                    .eq(Option::getQuestionId, question.getId())
                    .orderByAsc(Option::getSortNo));
            vo.setOptions(options.stream().map(o -> {
                OptionVO ov = new OptionVO();
                BeanUtil.copyProperties(o, ov);
                return ov;
            }).collect(Collectors.toList()));
        }
        return vo;
    }

    private void saveOptions(Long questionId, List<OptionDTO> options) {
        if (CollectionUtils.isEmpty(options)) {
            return;
        }
        for (int i = 0; i < options.size(); i++) {
            OptionDTO dto = options.get(i);
            Option option = new Option();
            option.setQuestionId(questionId);
            option.setContent(dto.getContent());
            option.setIsCorrect(dto.getIsCorrect());
            option.setSortNo(dto.getSortNo() != null ? dto.getSortNo() : i);
            optionMapper.insert(option);
        }
    }

    private void evictQuestionCache(Long id) {
        redisTemplate.delete(RedisConstants.QUESTION_DETAIL_PREFIX + id);
        // 清理可能的空值占位
        Set<String> hotKeys = redisTemplate.keys(RedisConstants.QUESTION_HOT_PREFIX + "*");
        if (hotKeys != null) {
            redisTemplate.delete(hotKeys);
        }
    }
}
