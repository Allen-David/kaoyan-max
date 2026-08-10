package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.WrongQuestionService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "错题本", description = "错题列表 / 错题刷题 / 标记已掌握")
@RestController
@RequestMapping("/api/wrong-questions")
@RequiredArgsConstructor
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;

    @Operation(summary = "错题本列表")
    @GetMapping
    public Result<PageResult<QuestionVO>> page(PageQuery query) {
        return Result.ok(wrongQuestionService.page(query));
    }

    @Operation(summary = "错题本刷题")
    @GetMapping("/practice")
    public Result<List<QuestionVO>> practice(@RequestParam(defaultValue = "10") Integer n) {
        return Result.ok(wrongQuestionService.practice(n));
    }

    @OperationLog("标记错题已掌握")
    @Operation(summary = "标记已掌握，移出错题本")
    @DeleteMapping("/{id}")
    public Result<Void> markMastered(@PathVariable Long id) {
        wrongQuestionService.markMastered(id);
        return Result.ok();
    }
}
