package com.situ.kaoyanmax.admin.controller;

import com.situ.kaoyanmax.admin.service.AdminService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-资料审核")
@RestController
@RequestMapping("/api/admin/materials")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminMaterialController {

    private final AdminService adminService;

    @OperationLog("审核资料")
    @Operation(summary = "审核资料（status 1=通过 2=驳回）")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestParam Integer status) {
        adminService.auditMaterial(id, status);
        return Result.ok();
    }
}
