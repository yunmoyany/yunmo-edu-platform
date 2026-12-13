package com.yunmo.edu.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * PageUtils 单元测试:分页参数夹紧到安全区间(page>=1、1<=pageSize<=100)。
 *
 * <p>防止 page=0 / pageSize=1000000 这类参数拖垮数据库或绕过业务分页。</p>
 */
class PageUtilsTest {

    @Test
    @DisplayName("normalizePage: null / 0 / 负数一律按 1 处理,正常值原样返回")
    void normalizePageClampsToMinimumOne() {
        assertAll(
                () -> assertEquals(1, PageUtils.normalizePage(null), "null -> 1"),
                () -> assertEquals(1, PageUtils.normalizePage(0), "0 -> 1"),
                () -> assertEquals(1, PageUtils.normalizePage(-1), "-1 -> 1"),
                () -> assertEquals(1, PageUtils.normalizePage(Integer.MIN_VALUE), "极值 -> 1"),
                () -> assertEquals(1, PageUtils.normalizePage(1), "1 原样"),
                () -> assertEquals(25, PageUtils.normalizePage(25), "正常页码原样"),
                () -> assertEquals(Integer.MAX_VALUE, PageUtils.normalizePage(Integer.MAX_VALUE),
                        "页码上界不夹紧(由 SQL 返回空结果)")
        );
    }

    @Test
    @DisplayName("normalizePageSize: null/0/负数 -> 10;超过 100 -> 100;区间内原样")
    void normalizePageSizeClampsBetweenOneAndHundred() {
        assertAll(
                () -> assertEquals(10, PageUtils.normalizePageSize(null), "null -> 默认 10"),
                () -> assertEquals(10, PageUtils.normalizePageSize(0), "0 -> 默认 10"),
                () -> assertEquals(10, PageUtils.normalizePageSize(-5), "负数 -> 默认 10"),
                () -> assertEquals(10, PageUtils.normalizePageSize(Integer.MIN_VALUE)),
                () -> assertEquals(1, PageUtils.normalizePageSize(1), "下界 1 保留"),
                () -> assertEquals(50, PageUtils.normalizePageSize(50), "区间内原样"),
                () -> assertEquals(100, PageUtils.normalizePageSize(100), "上界 100 保留"),
                () -> assertEquals(100, PageUtils.normalizePageSize(101), "101 -> 100"),
                () -> assertEquals(100, PageUtils.normalizePageSize(1_000_000), "百万 -> 100(防拉全表)"),
                () -> assertEquals(100, PageUtils.normalizePageSize(Integer.MAX_VALUE))
        );
    }

    @Test
    @DisplayName("常量约定:默认 1/10,pageSize 安全区间 1..100")
    void constantsAreConsistent() {
        assertAll(
                () -> assertEquals(1, PageUtils.DEFAULT_PAGE),
                () -> assertEquals(10, PageUtils.DEFAULT_PAGE_SIZE),
                () -> assertEquals(1, PageUtils.MIN_PAGE_SIZE),
                () -> assertEquals(100, PageUtils.MAX_PAGE_SIZE),
                () -> assertEquals(PageUtils.DEFAULT_PAGE, PageUtils.normalizePage(null)),
                () -> assertEquals(PageUtils.DEFAULT_PAGE_SIZE, PageUtils.normalizePageSize(null))
        );
    }
}
