package com.lvpai.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/** 分页参数收敛：page 从 1 开始，size 默认 10、上限 100（需求 5.1） */
public final class Pages {

    private Pages() {
    }

    public static <T> Page<T> of(Integer page, Integer size) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : Math.min(size, 100);
        return new Page<>(p, s);
    }
}
