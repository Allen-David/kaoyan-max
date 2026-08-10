package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.QuestionService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.QuestionDTO;
import com.situ.kaoyanmax.model.dto.QuestionQueryDTO;
import com.situ.kaoyanmax.model.vo.QuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "题目管理", description = "题目分页 / 详情 / 增删改")
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @Operation(summary = "分页查询题目")
    @GetMapping
    public Result<PageResult<QuestionVO>> page(QuestionQueryDTO query) {
        return Result.ok(questionService.page(query));
    }

    @Operation(summary = "题目详情（含选项）")
    @GetMapping("/{id}")
    public Result<QuestionVO> detail(@PathVariable Long id) {
        return Result.ok(questionService.detail(id));
    }

    @OperationLog("新增题目")
    @Operation(summary = "新增题目（含选项）")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Long> add(@Valid @RequestBody QuestionDTO dto) {
        return Result.ok(questionService.add(dto));
    }

    @OperationLog("修改题目")
    @Operation(summary = "修改题目")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody QuestionDTO dto) {
        questionService.update(id, dto);
        return Result.ok();
    }

    @OperationLog("删除题目")
    @Operation(summary = "删除题目（软删除）")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return Result.ok();
    }
}
