package com.campus.book.config;

import com.campus.book.entity.User;
import com.campus.book.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeError(response, 401, "未登录，请先登录");
            return false;
        }

        Integer userId = jwtUtil.getUserId(authHeader.substring(7));
        if (userId == null) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            writeError(response, 401, "用户不存在");
            return false;
        }

        if ("disabled".equals(user.getStatus())) {
            writeError(response, 403, "账号已被禁用");
            return false;
        }

        // 将当前用户存入 request attribute
        request.setAttribute("currentUser", user);
        return true;
    }

    private void writeError(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"msg\":\"" + msg + "\"}");
    }
}
