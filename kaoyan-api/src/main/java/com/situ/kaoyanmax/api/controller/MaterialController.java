package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.MaterialService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.MaterialDTO;
import com.situ.kaoyanmax.model.entity.Material;
import com.situ.kaoyanmax.model.vo.MaterialVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "资料分享")
@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @Operation(summary = "分页查询资料")
    @GetMapping
    public Result<PageResult<MaterialVO>> page(PageQuery query,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(required = false) String keyword) {
        return Result.ok(materialService.page(query, category, keyword));
    }

    @Operation(summary = "资料详情")
    @GetMapping("/{id}")
    public Result<MaterialVO> detail(@PathVariable Long id) {
        return Result.ok(materialService.detail(id));
    }

    @OperationLog("上传资料")
    @Operation(summary = "上传资料")
    @PostMapping("/upload")
    public Result<Long> upload(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam(required = false) String description,
                               @RequestParam(defaultValue = "0") Integer downloadPoints,
                               @RequestParam("file") MultipartFile file) {
        MaterialDTO dto = new MaterialDTO();
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setCategory(category);
        dto.setDownloadPoints(downloadPoints);
        return Result.ok(materialService.upload(dto, file));
    }

    @Operation(summary = "下载资料")
    @GetMapping("/{id}/download")
    public Result<String> download(@PathVariable Long id) {
        return Result.ok(materialService.download(id));
    }

    @OperationLog("收藏资料")
    @Operation(summary = "收藏资料")
    @PostMapping("/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        materialService.favorite(id);
        return Result.ok();
    }

    @OperationLog("取消收藏资料")
    @Operation(summary = "取消收藏资料")
    @DeleteMapping("/{id}/favorite")
    public Result<Void> cancelFavorite(@PathVariable Long id) {
        materialService.cancelFavorite(id);
        return Result.ok();
    }

    @OperationLog("评价资料")
    @Operation(summary = "评价资料")
    @PostMapping("/{id}/comments")
    public Result<Void> comment(@PathVariable Long id,
                                @RequestParam String content,
                                @RequestParam Integer rating) {
        materialService.comment(id, content, rating);
        return Result.ok();
    }

    @Operation(summary = "我上传的资料")
    @GetMapping("/my")
    public Result<PageResult<Material>> myUploads(PageQuery query) {
        return Result.ok(materialService.myUploads(query));
    }
}
