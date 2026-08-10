package com.situ.kaoyanmax.admin.controller;

import com.situ.kaoyanmax.admin.service.AdminService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-用户管理")
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminService adminService;

    @Operation(summary = "用户分页")
    @GetMapping
    public Result<PageResult<User>> page(PageQuery query,
                                         @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.userPage(query, keyword));
    }

    @OperationLog("启用/禁用用户")
    @Operation(summary = "启用/禁用用户（status 0=正常 1=禁用）")
    @PutMapping("/{id}/status")
    public Result<Void> setUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.setUserStatus(id, status);
        return Result.ok();
    }
}
