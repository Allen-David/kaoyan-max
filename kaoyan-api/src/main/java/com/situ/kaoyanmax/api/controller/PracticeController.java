package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.PracticeService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.PracticeSubmitDTO;
import com.situ.kaoyanmax.model.vo.PracticeStatsVO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import com.situ.kaoyanmax.model.vo.SubmitResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "在线刷题", description = "顺序 / 随机 / 提交判分 / 统计")
@RestController
@RequestMapping("/api/practice")
@RequiredArgsConstructor
public class PracticeController {

    private final PracticeService practiceService;

    @Operation(summary = "顺序刷题（按章节，offset 从 0 开始）")
    @GetMapping("/sequential")
    public Result<QuestionVO> sequential(@RequestParam(required = false) Long subjectId,
                                         @RequestParam(required = false) Long chapterId,
                                         @RequestParam(defaultValue = "0") Integer offset) {
        return Result.ok(practiceService.sequential(subjectId, chapterId, offset));
    }

    @Operation(summary = "随机刷题")
    @GetMapping("/random")
    public Result<List<QuestionVO>> random(@RequestParam(required = false) Long subjectId,
                                           @RequestParam(required = false) Long chapterId,
                                           @RequestParam(defaultValue = "10") Integer n) {
        return Result.ok(practiceService.random(subjectId, chapterId, n));
    }

    @OperationLog("提交答案")
    @Operation(summary = "提交单题答案，返回正误+解析")
    @PostMapping("/submit")
    public Result<SubmitResultVO> submit(@Valid @RequestBody PracticeSubmitDTO dto) {
        return Result.ok(practiceService.submit(dto));
    }

    @Operation(summary = "答题统计")
    @GetMapping("/stats")
    public Result<PracticeStatsVO> stats() {
        return Result.ok(practiceService.stats());
    }
}
