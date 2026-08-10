package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.PlanService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.CheckInDTO;
import com.situ.kaoyanmax.model.dto.PlanDTO;
import com.situ.kaoyanmax.model.entity.Plan;
import com.situ.kaoyanmax.model.entity.PlanTask;
import com.situ.kaoyanmax.model.vo.CheckInStatVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学习计划与打卡")
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @Operation(summary = "我的计划分页")
    @GetMapping
    public Result<PageResult<Plan>> page(PageQuery query) {
        return Result.ok(planService.page(query));
    }

    @Operation(summary = "计划详情")
    @GetMapping("/{id}")
    public Result<Plan> detail(@PathVariable Long id) {
        return Result.ok(planService.detail(id));
    }

    @OperationLog("创建计划")
    @Operation(summary = "创建计划")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody PlanDTO dto) {
        return Result.ok(planService.create(dto));
    }

    @OperationLog("修改计划")
    @Operation(summary = "修改计划")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PlanDTO dto) {
        planService.update(id, dto);
        return Result.ok();
    }

    @OperationLog("删除计划")
    @Operation(summary = "删除计划")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "计划任务列表")
    @GetMapping("/{id}/tasks")
    public Result<List<PlanTask>> tasks(@PathVariable Long id) {
        return Result.ok(planService.tasks(id));
    }

    @OperationLog("完成任务")
    @Operation(summary = "标记任务完成")
    @PutMapping("/tasks/{taskId}/done")
    public Result<Void> doneTask(@PathVariable Long taskId) {
        planService.doneTask(taskId);
        return Result.ok();
    }

    @OperationLog("每日打卡")
    @Operation(summary = "每日打卡")
    @PostMapping("/check-in")
    public Result<Void> checkIn(@Valid @RequestBody CheckInDTO dto) {
        planService.checkIn(dto);
        return Result.ok();
    }

    @Operation(summary = "打卡统计")
    @GetMapping("/stats")
    public Result<CheckInStatVO> stats() {
        return Result.ok(planService.stats());
    }
}
