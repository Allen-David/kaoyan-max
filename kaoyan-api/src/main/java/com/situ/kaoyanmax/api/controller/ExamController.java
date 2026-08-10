package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.ExamService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.ExamPaperDTO;
import com.situ.kaoyanmax.model.dto.SubmitExamDTO;
import com.situ.kaoyanmax.model.entity.ExamPaper;
import com.situ.kaoyanmax.model.vo.ExamPaperVO;
import com.situ.kaoyanmax.model.vo.RankVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 模拟考试
 */
@Tag(name = "模拟考试")
@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @Operation(summary = "分页查询已发布试卷")
    @GetMapping
    public Result<PageResult<ExamPaper>> page(PageQuery query) {
        return Result.ok(examService.page(query));
    }

    @Operation(summary = "试卷详情（含题目与选项）")
    @GetMapping("/{id}")
    public Result<ExamPaperVO> detail(@PathVariable Long id) {
        return Result.ok(examService.detail(id));
    }

    @OperationLog("开始考试")
    @Operation(summary = "开始考试")
    @PostMapping("/{id}/start")
    public Result<Long> start(@PathVariable Long id) {
        return Result.ok(examService.start(id));
    }

    @OperationLog("提交试卷")
    @Operation(summary = "交卷")
    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@Valid @RequestBody SubmitExamDTO dto) {
        return Result.ok(examService.submit(dto));
    }

    @Operation(summary = "考试排行榜")
    @GetMapping("/{id}/rank")
    public Result<List<RankVO>> rank(@PathVariable Long id) {
        return Result.ok(examService.rank(id));
    }

    @OperationLog("创建试卷")
    @Operation(summary = "创建试卷")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Long> createPaper(@Valid @RequestBody ExamPaperDTO dto) {
        return Result.ok(examService.createPaper(dto));
    }

    @OperationLog("发布试卷")
    @Operation(summary = "发布试卷")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/publish")
    public Result<Void> publishPaper(@PathVariable Long id) {
        examService.publishPaper(id);
        return Result.ok();
    }
}
