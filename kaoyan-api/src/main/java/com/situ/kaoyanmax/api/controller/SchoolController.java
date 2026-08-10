package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.SchoolService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.SchoolQueryDTO;
import com.situ.kaoyanmax.model.entity.School;
import com.situ.kaoyanmax.model.entity.ScoreLine;
import com.situ.kaoyanmax.model.vo.SchoolVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "院校信息", description = "院校信息查询、对比与收藏")
@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @Operation(summary = "院校分页查询")
    @GetMapping
    public Result<PageResult<SchoolVO>> page(SchoolQueryDTO query) {
        return Result.ok(schoolService.page(query));
    }

    @Operation(summary = "院校详情")
    @GetMapping("/{id}")
    public Result<SchoolVO> detail(@PathVariable Long id) {
        return Result.ok(schoolService.detail(id));
    }

    @Operation(summary = "院校历年分数线")
    @GetMapping("/{id}/score-lines")
    public Result<List<ScoreLine>> scoreLines(@PathVariable Long id,
                                              @RequestParam(required = false) Long majorId,
                                              @RequestParam(required = false) Integer year) {
        return Result.ok(schoolService.scoreLines(id, majorId, year));
    }

    @Operation(summary = "院校对比")
    @GetMapping("/compare")
    public Result<List<SchoolVO>> compare(@RequestParam List<Long> ids) {
        return Result.ok(schoolService.compare(ids));
    }

    @Operation(summary = "我的院校收藏列表")
    @GetMapping("/favorites")
    public Result<PageResult<School>> myFavorites(PageQuery query) {
        return Result.ok(schoolService.myFavorites(query));
    }

    @Operation(summary = "收藏院校")
    @OperationLog("收藏院校")
    @PostMapping("/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        schoolService.favorite(id);
        return Result.ok();
    }

    @Operation(summary = "取消收藏院校")
    @OperationLog("取消收藏院校")
    @DeleteMapping("/{id}/favorite")
    public Result<Void> cancelFavorite(@PathVariable Long id) {
        schoolService.cancelFavorite(id);
        return Result.ok();
    }
}
