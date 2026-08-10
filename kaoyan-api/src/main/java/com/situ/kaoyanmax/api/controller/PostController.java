package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.PostService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.PostDTO;
import com.situ.kaoyanmax.model.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "经验交流社区", description = "帖子分页 / 详情 / 发帖 / 修改 / 删除 / 点赞 / 收藏")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Operation(summary = "分页查询帖子")
    @GetMapping
    public Result<PageResult<PostVO>> page(PageQuery query,
                                           @RequestParam(required = false) String keyword) {
        return Result.ok(postService.page(query, keyword));
    }

    @Operation(summary = "帖子详情")
    @GetMapping("/{id}")
    public Result<PostVO> detail(@PathVariable Long id) {
        return Result.ok(postService.detail(id));
    }

    @OperationLog("发帖")
    @Operation(summary = "发帖")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody PostDTO dto) {
        return Result.ok(postService.create(dto));
    }

    @OperationLog("修改帖子")
    @Operation(summary = "修改帖子")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PostDTO dto) {
        postService.update(id, dto);
        return Result.ok();
    }

    @OperationLog("删除帖子")
    @Operation(summary = "删除帖子")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return Result.ok();
    }

    @OperationLog("点赞帖子")
    @Operation(summary = "点赞帖子")
    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        postService.like(id);
        return Result.ok();
    }

    @OperationLog("收藏帖子")
    @Operation(summary = "收藏帖子")
    @PostMapping("/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        postService.favorite(id);
        return Result.ok();
    }
}
