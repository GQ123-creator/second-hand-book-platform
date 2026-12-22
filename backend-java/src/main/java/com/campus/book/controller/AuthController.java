package com.campus.book.controller;

import com.campus.book.common.Result;
import com.campus.book.config.JwtUtil;
import com.campus.book.entity.User;
import com.campus.book.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.campus.book.common.TextUtil.trim;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> body) {
        String userNo = trim(body.get("user_no"));
        String userName = trim(body.get("user_name"));
        String password = trim(body.get("password"));
        String phone = trim(body.get("phone"));

        if (userNo.isEmpty() || userName.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            return Result.error("所有字段均为必填项");
        }
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号");
        }
        if (password.length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (userRepository.existsByUserNo(userNo)) {
            return Result.error("该学号/工号已被注册");
        }

        User user = new User();
        user.setUserNo(userNo);
        user.setUserName(userName);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setRole("user");
        user.setStatus("pending");
        userRepository.save(user);

        return Result.ok("注册成功，请等待管理员审核");
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> body) {
        String userNo = trim(body.get("user_no"));
        String password = trim(body.get("password"));

        if (userNo.isEmpty() || password.isEmpty()) {
            return Result.error("请输入账号和密码");
        }

        User user = userRepository.findByUserNo(userNo).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("账号或密码错误");
        }
        if ("pending".equals(user.getStatus())) {
            return Result.error(403, "账号正在审核中，请耐心等待");
        }
        if ("disabled".equals(user.getStatus())) {
            return Result.error(403, "账号已被禁用，请联系管理员");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getUserNo(), user.getRole());
        return Result.ok("登录成功", Map.of("token", token, "user", user.toMap()));
    }
}
