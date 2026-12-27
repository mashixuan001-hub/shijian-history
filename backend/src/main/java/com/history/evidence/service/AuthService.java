package com.history.evidence.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.history.evidence.common.JwtUtil;
import com.history.evidence.entity.User;
import com.history.evidence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Resource
    private UserMapper userMapper;

    /**
     * 登录，返回 {token, user}
     */
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!user.getPassword().equalsIgnoreCase(DigestUtils.md5DigestAsHex(password.getBytes()))) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被封禁，请联系管理员");
        }
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        user.setPassword(null);
        result.put("user", user);
        return result;
    }

    /**
     * 注册（默认普通爱好者角色）
     */
    public User register(String username, String password, String realName) {
        Long count = userMapper.selectCount(new QueryWrapper<User>().eq("username", username));
        if (count > 0) {
            throw new RuntimeException("用户名已被占用");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setRealName(realName == null || realName.isEmpty() ? username : realName);
        user.setRole(1);
        user.setStatus(1);
        user.setBio("新注册的历史爱好者");
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }
}
