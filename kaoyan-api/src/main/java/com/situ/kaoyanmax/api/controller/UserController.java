package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.FileService;
import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.dto.ChangePasswordDTO;
import com.situ.kaoyanmax.model.dto.UpdateProfileDTO;
import com.situ.kaoyanmax.model.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "用户中心", description = "个人资料 / 头像 / 密码")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    @Operation(summary = "个人资料")
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.ok(userService.getCurrentUser());
    }

    @OperationLog("修改个人资料")
    @Operation(summary = "修改个人资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        userService.updateProfile(dto);
        return Result.ok();
    }

    @OperationLog("修改密码")
    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(dto);
        return Result.ok();
    }

    @OperationLog("上传头像")
    @Operation(summary = "上传头像")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String objectName = fileService.upload(file, "avatar");
        userService.updateAvatar(objectName);
        return Result.ok(fileService.getAccessUrl(objectName));
    }
}
