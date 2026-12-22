package com.campus.book.common;

import com.campus.book.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class UserContext {

    public static User getCurrentUser() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;
        HttpServletRequest request = attrs.getRequest();
        return (User) request.getAttribute("currentUser");
    }

    public static Integer getUserId() {
        User user = getCurrentUser();
        return user != null ? user.getUserId() : null;
    }
}
