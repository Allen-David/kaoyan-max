package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialDTO {

    @NotBlank(message = "资料标题不能为空")
    private String title;
    private String description;
    @NotBlank(message = "资料分类不能为空")
    private String category;
    @NotNull(message = "下载所需积分不能为空")
    private Integer downloadPoints;
}
