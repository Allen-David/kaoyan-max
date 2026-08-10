package com.situ.kaoyanmax.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "ok"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    SERVER_ERROR(500, "服务器内部错误"),

    // 业务码 1xxx ~ 9xxx
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_DISABLED(1004, "账号已被禁用"),
    OLD_PASSWORD_ERROR(1005, "原密码错误"),
    VERIFICATION_CODE_ERROR(1006, "验证码错误"),

    QUESTION_NOT_EXIST(2001, "题目不存在"),
    QUESTION_OPTION_ERROR(2002, "选项数据不合法"),
    EXAM_NOT_EXIST(3001, "考试不存在"),
    EXAM_NOT_STARTED(3002, "考试尚未开始"),
    EXAM_ENDED(3003, "考试已结束"),
    EXAM_TIME_OUT(3004, "考试时间已到，自动交卷"),
    PLAN_NOT_EXIST(4001, "计划不存在"),
    ALREADY_CHECK_IN(4002, "今日已打卡"),
    SCHOOL_NOT_EXIST(5001, "院校不存在"),
    POST_NOT_EXIST(6001, "帖子不存在"),
    POST_LOCKED(6002, "帖子已被锁定"),
    MATERIAL_NOT_EXIST(7001, "资料不存在"),
    MATERIAL_NOT_AUDITED(7002, "资料未通过审核"),
    POINTS_NOT_ENOUGH(7003, "积分不足"),
    FILE_UPLOAD_ERROR(7004, "文件上传失败");

    private final int code;
    private final String message;
}
