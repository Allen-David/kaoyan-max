package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资料表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_material")
public class Material extends BaseEntity {

    private Long userId;
    private String title;
    private String description;
    /** 分类：真题/笔记/视频/其他 */
    private String category;
    /** 文件存储路径（MinIO objectName） */
    private String filePath;
    /** 原始文件名 */
    private String fileName;
    private Long fileSize;
    /** 文件类型（pdf/mp4/zip…） */
    private String fileType;
    /** 下载所需积分 */
    private Integer downloadPoints;
    private Integer downloadCount;
    /** 评分（平均分 *10 存整数） */
    private Integer score;
    /** 审核状态 0=待审核 1=通过 2=驳回 */
    private Integer status;
}
