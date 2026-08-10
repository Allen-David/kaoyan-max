package com.situ.kaoyanmax.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.situ.kaoyanmax.api.mapper.WrongQuestionMapper;
import com.situ.kaoyanmax.api.service.QuestionService;
import com.situ.kaoyanmax.api.service.WrongQuestionService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.entity.WrongQuestion;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final WrongQuestionMapper wrongQuestionMapper;
    private final QuestionService questionService;

    @Override
    public PageResult<QuestionVO> page(PageQuery query) {
        Long userId = UserContext.getUserId();
        Page<WrongQuestion> page = new Page<>(query.getPage(), query.getSize());
        IPage<WrongQuestion> result = wrongQuestionMapper.selectPage(page,
                new LambdaQueryWrapper<WrongQuestion>()
                        .eq(WrongQuestion::getUserId, userId)
                        .eq(WrongQuestion::getStatus, 0)
                        .orderByDesc(WrongQuestion::getLastWrongTime));
        List<QuestionVO> records = result.getRecords().stream()
                .map(wq -> questionService.getById(wq.getQuestionId()))
                .filter(q -> q != null)
                .map(q -> questionService.toVO(q, false))
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public List<QuestionVO> practice(Integer n) {
        int count = n == null ? 10 : Math.min(n, 50);
        Long userId = UserContext.getUserId();
        List<WrongQuestion> wrongs = wrongQuestionMapper.selectList(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getStatus, 0)
                .last("LIMIT " + count));
        if (wrongs.isEmpty()) {
            return Collections.emptyList();
        }
        return wrongs.stream()
                .map(wq -> questionService.getById(wq.getQuestionId()))
                .filter(q -> q != null)
                .map(q -> questionService.toVO(q, true))
                .collect(Collectors.toList());
    }

    @Override
    public void markMastered(Long id) {
        WrongQuestion wq = wrongQuestionMapper.selectById(id);
        if (wq == null || !wq.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        wq.setStatus(1);
        wrongQuestionMapper.updateById(wq);
    }
}
