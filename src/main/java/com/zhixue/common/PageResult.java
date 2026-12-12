package com.zhixue.common;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页返回结构（接口设计文档 §2.6）。
 */
@Data
public class PageResult<T> {

    /** 总记录数 */
    private long total;

    /** 当前页码（从 1 开始） */
    private long page;

    /** 每页条数 */
    private long size;

    /** 当前页数据 */
    private List<T> list;

    public static <T> PageResult<T> of(long total, long page, long size, List<T> list) {
        PageResult<T> r = new PageResult<>();
        r.total = total;
        r.page = page;
        r.size = size;
        r.list = list;
        return r;
    }

    /** 内存分页：对已查出的全量 list 按 page/size 切片（课程数据量小，无需推 SQL 分页） */
    public static <T> PageResult<T> of(List<T> list, long page, long size) {
        long total = list.size();
        long from = (page - 1) * size;
        if (from >= total) {
            return PageResult.of(total, page, size, new ArrayList<>());
        }
        long to = Math.min(from + size, total);
        return PageResult.of(total, page, size, new ArrayList<>(list.subList((int) from, (int) to)));
    }
}
