package com.situ.kaoyanmax.model.dto;

import com.situ.kaoyanmax.common.base.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SchoolQueryDTO extends PageQuery {

    private String keyword;
    private String province;
    /** 0=普通 1=985 2=211 3=985且211 */
    private Integer level;
    private String type;
}
