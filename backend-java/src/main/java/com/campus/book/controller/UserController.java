package com.campus.book.controller;

import com.campus.book.common.Result;
import com.campus.book.common.UserContext;
import com.campus.book.entity.User;
import com.campus.book.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ==================== 管理员接口 ====================

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int per_page,
                       @RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String role,
                       @RequestParam(defaultValue = "") String status) {
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<User> p = userRepository.search(keyword, role, status, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(User::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @PutMapping("/audit/{userId}")
    public Result audit(@PathVariable Integer userId, @RequestBody Map<String, String> body) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        String action = body.get("action");
        if ("approve".equals(action)) {
            user.setStatus("active");
            userRepository.save(user);
            return Result.ok("已审核通过");
        } else if ("reject".equals(action)) {
            user.setStatus("disabled");
            userRepository.save(user);
            return Result.ok("已拒绝");
        }
        return Result.error("无效操作");
    }

    @PutMapping("/toggle/{userId}")
    public Result toggle(@PathVariable Integer userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        if ("admin".equals(user.getRole())) return Result.error("不能禁用管理员账号");
        if ("active".equals(user.getStatus())) {
            user.setStatus("disabled");
            userRepository.save(user);
            return Result.ok("已禁用");
        } else if ("disabled".equals(user.getStatus())) {
            user.setStatus("active");
            userRepository.save(user);
            return Result.ok("已启用");
        }
        return Result.error("该用户状态不允许操作");
    }

    @PutMapping("/reset-password/{userId}")
    public Result resetPassword(@PathVariable Integer userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        user.setPassword(passwordEncoder.encode("123456"));
        userRepository.save(user);
        return Result.ok("密码已重置为 123456");
    }

    // ==================== 通用接口 ====================

    @GetMapping("/profile")
    public Result getProfile() {
        return Result.ok(UserContext.getCurrentUser().toMap());
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody Map<String, String> body) {
        User user = UserContext.getCurrentUser();
        if (body.containsKey("user_name")) {
            String name = body.get("user_name").trim();
            if (name.isEmpty() || name.length() > 50) return Result.error("姓名格式不正确");
            user.setUserName(name);
        }
        if (body.containsKey("phone")) {
            String phone = body.get("phone").trim();
            if (!phone.matches("^1[3-9]\\d{9}$")) return Result.error("请输入正确的手机号");
            user.setPhone(phone);
        }
        userRepository.save(user);
        return Result.ok("修改成功", user.toMap());
    }

    @PutMapping("/password")
    public Result changePassword(@RequestBody Map<String, String> body) {
        User user = UserContext.getCurrentUser();
        String oldPwd = body.getOrDefault("old_password", "");
        String newPwd = body.getOrDefault("new_password", "");
        if (oldPwd.isEmpty() || newPwd.isEmpty()) return Result.error("请填写原密码和新密码");
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) return Result.error("原密码错误");
        if (newPwd.length() < 6) return Result.error("新密码长度不能少于6位");
        user.setPassword(passwordEncoder.encode(newPwd));
        userRepository.save(user);
        return Result.ok("密码修改成功");
    }
}
