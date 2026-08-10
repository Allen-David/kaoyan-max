package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 院校收藏表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_favorite_school")
public class FavoriteSchool extends BaseEntity {

    private Long userId;
    private Long schoolId;
}
