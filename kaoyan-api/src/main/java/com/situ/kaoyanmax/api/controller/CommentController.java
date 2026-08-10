package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.CommentService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.CommentDTO;
import com.situ.kaoyanmax.model.entity.Comment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "帖子评论", description = "评论列表 / 发表评论")
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "查询帖子评论列表")
    @GetMapping("/posts/{postId}")
    public Result<List<Comment>> list(@PathVariable Long postId) {
        return Result.ok(commentService.list(postId));
    }

    @OperationLog("发表评论")
    @Operation(summary = "发表评论")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CommentDTO dto) {
        return Result.ok(commentService.create(dto));
    }
}
