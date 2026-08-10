package com.situ.kaoyanmax.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询统一响应封装
 */
@Data
public class PageResult<T> implements Serializable {

    /** 当前页 */
    private long page;
    /** 每页大小 */
    private long size;
    /** 总记录数 */
    private long total;
    /** 总页数 */
    private long pages;
    /** 数据列表 */
    private List<T> records;

    public PageResult() {
    }

    public PageResult(long page, long size, long total, List<T> records) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.pages = size == 0 ? 0 : (total + size - 1) / size;
        this.records = records;
    }
}
