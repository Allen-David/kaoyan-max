package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.annotation.RateLimit;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.LoginDTO;
import com.situ.kaoyanmax.model.dto.RegisterDTO;
import com.situ.kaoyanmax.model.vo.LoginVO;
import com.situ.kaoyanmax.model.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口", description = "注册 / 登录 / 当前用户")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @OperationLog("用户注册")
    @RateLimit(count = 5, seconds = 60, byUser = false)
    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(userService.register(dto));
    }

    @RateLimit(count = 10, seconds = 60, byUser = false)
    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.getCurrentUser());
    }
}
