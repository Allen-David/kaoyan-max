package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileDTO {

    @Size(max = 20)
    private String nickname;
    @Email(message = "邮箱格式不正确")
    private String email;
    @Size(max = 20)
    private String phone;
    /** 0=未知 1=男 2=女 */
    private Integer gender;
    @Size(max = 200)
    private String intro;
}
