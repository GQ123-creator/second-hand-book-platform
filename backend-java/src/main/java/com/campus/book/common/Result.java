package com.campus.book.common;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class Result {
    private int code;
    private String msg;
    private Object data;

    private static Result of(int code, String msg, Object data) {
        Result r = new Result();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }

    public static Result ok() {
        return ok("success");
    }

    public static Result ok(String msg) {
        return of(200, msg, null);
    }

    public static Result ok(Object data) {
        return of(200, "success", data);
    }

    public static Result ok(String msg, Object data) {
        return of(200, msg, data);
    }

    public static Result error(int code, String msg) {
        return of(code, msg, null);
    }

    public static Result error(String msg) {
        return error(400, msg);
    }

    /** 构建分页结果 */
    public static Object pageData(java.util.List<?> list, long total, int page, int perPage) {
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        map.put("page", page);
        map.put("per_page", perPage);
        map.put("pages", (int) Math.ceil((double) total / perPage));
        return map;
    }
}
