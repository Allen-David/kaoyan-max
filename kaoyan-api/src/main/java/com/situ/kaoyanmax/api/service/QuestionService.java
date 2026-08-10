package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.QuestionDTO;
import com.situ.kaoyanmax.model.dto.QuestionQueryDTO;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.vo.QuestionVO;

public interface QuestionService extends IService<Question> {

    PageResult<QuestionVO> page(QuestionQueryDTO query);

    QuestionVO detail(Long id);

    Long add(QuestionDTO dto);

    void update(Long id, QuestionDTO dto);

    void delete(Long id);

    /** 题目转 VO（含选项） */
    QuestionVO toVO(Question question, boolean withOptions);
}
