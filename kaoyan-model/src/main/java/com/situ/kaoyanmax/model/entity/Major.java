package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 专业表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_major")
public class Major extends BaseEntity {

    private Long schoolId;
    private String name;
    private String code;
    private String direction;
}
