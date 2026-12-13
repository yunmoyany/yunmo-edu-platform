package com.yunmo.edu.utils;

/**
 * 分页参数边界工具(纯静态方法,无 Spring 依赖)
 *
 * 【职责】把前端传来的 page / pageSize 夹紧到安全区间,避免出现:
 *   1. page = 0 或负数 —— MP 会拼出非法 OFFSET,某些数据库直接报错;
 *   2. pageSize = 0 / 负数 —— 语义无意义;
 *   3. pageSize = 1000000 —— 一次拉全表,既是性能风险也是数据爬取风险。
 * 【规则】page >= 1;1 <= pageSize <= 100;null 走默认值(page=1, pageSize=10)。
 * 【调用方】EmpServiceImpl / ClazzServiceImpl / StudentServiceImpl / LogServiceImpl 的分页方法。
 */
public final class PageUtils {

    /** 默认页码 */
    public static final int DEFAULT_PAGE = 1;
    /** 默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 10;
    /** 每页条数下限 */
    public static final int MIN_PAGE_SIZE = 1;
    /** 每页条数上限(超过按上限处理) */
    public static final int MAX_PAGE_SIZE = 100;

    private PageUtils() {
    }

    /**
     * 夹紧页码:null 或 < 1 一律按 1 处理
     *
     * @param page 原始页码
     * @return 合法页码(>= 1)
     */
    public static int normalizePage(Integer page) {
        if (page == null || page < DEFAULT_PAGE) {
            return DEFAULT_PAGE;
        }
        return page;
    }

    /**
     * 夹紧每页条数:null 或 < 1 按默认 10;> 100 按 100
     *
     * @param pageSize 原始每页条数
     * @return 合法每页条数(1 ~ 100)
     */
    public static int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < MIN_PAGE_SIZE) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }
}
