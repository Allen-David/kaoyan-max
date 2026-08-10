package com.situ.kaoyanmax.api.service;

import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.ExamPaperDTO;
import com.situ.kaoyanmax.model.dto.SubmitExamDTO;
import com.situ.kaoyanmax.model.entity.ExamPaper;
import com.situ.kaoyanmax.model.vo.ExamPaperVO;
import com.situ.kaoyanmax.model.vo.RankVO;

import java.util.List;
import java.util.Map;

/**
 * 模拟考试服务
 */
public interface ExamService {

    /**
     * 分页查询已发布试卷（status=1），按创建时间倒序
     */
    PageResult<ExamPaper> page(PageQuery query);

    /**
     * 试卷详情：含题目列表（按 sortNo 排序，每题含选项）
     */
    ExamPaperVO detail(Long paperId);

    /**
     * 开始考试：校验试卷已发布，创建考试记录，返回 recordId
     */
    Long start(Long paperId);

    /**
     * 交卷：逐题判分，写明细，更新记录，写入排行榜，返回得分信息
     */
    Map<String, Object> submit(SubmitExamDTO dto);

    /**
     * 排行榜：取试卷前 100 名
     */
    List<RankVO> rank(Long paperId);

    /**
     * 管理员建卷：保存试卷（status=0）及题目关联，返回 paperId
     */
    Long createPaper(ExamPaperDTO dto);

    /**
     * 发布试卷：status=1
     */
    void publishPaper(Long paperId);
}
