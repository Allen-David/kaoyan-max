package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 院校表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_school")
public class School extends BaseEntity {

    private String name;
    /** Logo URL */
    private String logo;
    private String province;
    private String city;
    /** 0=普通 1=985 2=211 3=985且211 */
    private Integer level;
    /** 办学类型：综合/理工/师范... */
    private String type;
    private String intro;
}
