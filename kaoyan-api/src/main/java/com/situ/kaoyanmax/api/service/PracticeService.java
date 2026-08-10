package com.situ.kaoyanmax.api.service;

import com.situ.kaoyanmax.model.dto.PracticeSubmitDTO;
import com.situ.kaoyanmax.model.vo.PracticeStatsVO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import com.situ.kaoyanmax.model.vo.SubmitResultVO;

import java.util.List;

/**
 * 刷题服务：顺序 / 随机 / 提交判分 / 统计
 */
public interface PracticeService {

    QuestionVO sequential(Long subjectId, Long chapterId, Integer offset);

    List<QuestionVO> random(Long subjectId, Long chapterId, Integer n);

    SubmitResultVO submit(PracticeSubmitDTO dto);

    PracticeStatsVO stats();
}
