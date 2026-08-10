package com.situ.kaoyanmax.api.service;

import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.vo.QuestionVO;

import java.util.List;

/**
 * 错题本服务
 */
public interface WrongQuestionService {

    PageResult<QuestionVO> page(PageQuery query);

    List<QuestionVO> practice(Integer n);

    void markMastered(Long id);
}
