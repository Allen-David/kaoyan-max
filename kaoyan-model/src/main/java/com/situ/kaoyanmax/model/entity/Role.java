package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_role")
public class Role extends BaseEntity {

    /** 角色编码，如 ROLE_STUDENT / ROLE_ADMIN */
    private String code;
    /** 角色名称 */
    private String name;
}
