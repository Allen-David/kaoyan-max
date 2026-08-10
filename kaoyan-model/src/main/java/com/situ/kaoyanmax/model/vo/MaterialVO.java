package com.situ.kaoyanmax.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaterialVO {

    private Long id;
    private Long userId;
    private String username;
    private String title;
    private String description;
    private String category;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private Integer downloadPoints;
    private Integer downloadCount;
    /** 平均分（保留一位小数） */
    private Double avgScore;
    private Integer status;
    private LocalDateTime createTime;
    /** 当前用户是否已收藏 */
    private Boolean favorited;
}
