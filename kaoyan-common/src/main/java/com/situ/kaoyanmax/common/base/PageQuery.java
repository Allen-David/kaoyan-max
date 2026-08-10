package com.situ.kaoyanmax.common.base;

import lombok.Data;

/**
 * 分页查询基类
 */
@Data
public class PageQuery {

    /** 当前页，默认 1 */
    private Integer page = 1;
    /** 每页大小，默认 10 */
    private Integer size = 10;

    public Integer getPage() {
        return page == null || page < 1 ? 1 : page;
    }

    public Integer getSize() {
        return size == null || size < 1 ? 10 : Math.min(size, 100);
    }
}
