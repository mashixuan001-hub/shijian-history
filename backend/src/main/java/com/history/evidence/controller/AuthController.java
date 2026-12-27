package com.history.evidence.controller;

import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.User;
import com.history.evidence.mapper.UserMapper;
import com.history.evidence.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;
    @Resource
    private UserMapper userMapper;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return Result.ok(authService.login(body.get("username"), body.get("password")));
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody Map<String, String> body) {
        return Result.ok(authService.register(body.get("username"), body.get("password"), body.get("realName")));
    }

    @GetMapping("/me")
    public Result<User> me() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user != null) user.setPassword(null);
        return Result.ok(user);
    }
}
