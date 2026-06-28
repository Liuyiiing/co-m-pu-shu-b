package com.campushub.backend.common;

import java.util.List;

public record PageResponse<T>(
        long total,
        int pageNum,
        int pageSize,
        List<T> records
) {

    public static <T> PageResponse<T> empty(int pageNum, int pageSize) {
        return new PageResponse<>(0L, pageNum, pageSize, List.of());
    }
}
