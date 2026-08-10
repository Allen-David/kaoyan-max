package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资料收藏表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_material_favorite")
public class MaterialFavorite extends BaseEntity {

    private Long userId;
    private Long materialId;
}
