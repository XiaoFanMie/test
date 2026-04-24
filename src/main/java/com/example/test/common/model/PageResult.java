package com.example.test.common.model;

import java.util.List;
import lombok.Data;

@Data
public class PageResult<T> {
    private long total;
    private int pageNo;
    private int pageSize;
    private List<T> records;

    public static <T> PageResult<T> of(long total, int pageNo, int pageSize, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setPageNo(pageNo);
        result.setPageSize(pageSize);
        result.setRecords(records);
        return result;
    }
}
