package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.Comment;
import com.history.evidence.entity.EvidenceClaim;
import com.history.evidence.entity.Notification;
import com.history.evidence.entity.User;
import com.history.evidence.mapper.CommentMapper;
import com.history.evidence.mapper.EvidenceClaimMapper;
import com.history.evidence.mapper.NotificationMapper;
import com.history.evidence.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考据协作评论接口
 */
@RestController
@RequestMapping("/api")
public class CommentController {

    @Resource
    private CommentMapper commentMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private NotificationMapper notificationMapper;
    @Resource
    private EvidenceClaimMapper claimMapper;

    @GetMapping("/claims/{claimId}/comments")
    public Result<List<Map<String, Object>>> list(@PathVariable Long claimId) {
        List<Comment> comments = commentMapper.selectList(
                new QueryWrapper<Comment>().eq("claim_id", claimId).orderByAsc("create_time"));
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Comment c : comments) {
            User u = userMapper.selectById(c.getUserId());
            Map<String, Object> m = new HashMap<>();
            m.put("comment", c);
            m.put("userName", u != null ? u.getRealName() : "匿名");
            m.put("avatar", u != null ? u.getAvatar() : null);
            result.add(m);
        }
        return Result.ok(result);
    }

    @PostMapping("/comments")
    public Result<Comment> create(@RequestBody Comment comment) {
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }
        comment.setId(null);
        comment.setUserId(com.history.evidence.common.UserContext.getUserId());
        comment.setLikeCount(0);
        commentMapper.insert(comment);

        // 通知观点作者
        EvidenceClaim claim = claimMapper.selectById(comment.getClaimId());
        if (claim != null && !claim.getAuthorUserId().equals(comment.getUserId())) {
            Notification n = new Notification();
            n.setUserId(claim.getAuthorUserId());
            n.setType("观点被评论");
            n.setTitle("您的观点《" + claim.getClaimTitle() + "》收到新评论");
            n.setContent(comment.getContent());
            n.setIsRead(0);
            notificationMapper.insert(n);
        }
        return Result.ok(comment);
    }
}
