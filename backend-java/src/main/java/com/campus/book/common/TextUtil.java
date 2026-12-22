package com.campus.book.common;

/** 通用文本处理工具 */
public final class TextUtil {

    private TextUtil() {}

    /** 安全去空白：null 视为空串 */
    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
