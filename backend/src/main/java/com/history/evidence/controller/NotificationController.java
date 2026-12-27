package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.Notification;
import com.history.evidence.mapper.NotificationMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 消息通知接口
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Resource
    private NotificationMapper notificationMapper;

    @GetMapping("/my")
    public Result<List<Notification>> my(@RequestParam(required = false) Boolean unreadOnly) {
        QueryWrapper<Notification> qw = new QueryWrapper<>();
        qw.eq("user_id", UserContext.getUserId());
        if (Boolean.TRUE.equals(unreadOnly)) qw.eq("is_read", 0);
        qw.orderByDesc("create_time").last("limit 50");
        return Result.ok(notificationMapper.selectList(qw));
    }

    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        return Result.ok(notificationMapper.selectCount(new QueryWrapper<Notification>()
                .eq("user_id", UserContext.getUserId()).eq("is_read", 0)));
    }

    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id) {
        Notification n = notificationMapper.selectById(id);
        if (n != null) {
            n.setIsRead(1);
            notificationMapper.updateById(n);
        }
        return Result.ok();
    }

    @PostMapping("/read-all")
    public Result<Void> readAll() {
        List<Notification> list = notificationMapper.selectList(new QueryWrapper<Notification>()
                .eq("user_id", UserContext.getUserId()).eq("is_read", 0));
        for (Notification n : list) {
            n.setIsRead(1);
            notificationMapper.updateById(n);
        }
        return Result.ok();
    }

    /**
     * 接收通知参数（供测试）
     */
    @PostMapping("/test-send")
    public Result<Notification> testSend(@RequestBody Map<String, Object> body) {
        Notification n = new Notification();
        n.setUserId(Long.valueOf(body.get("userId").toString()));
        n.setType("系统公告");
        n.setTitle("测试通知");
        n.setContent("这是一条测试通知内容");
        n.setIsRead(0);
        notificationMapper.insert(n);
        return Result.ok(n);
    }
}
