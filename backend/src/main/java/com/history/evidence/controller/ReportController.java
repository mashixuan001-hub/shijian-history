package com.history.evidence.controller;

import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.Report;
import com.history.evidence.mapper.ReportMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 违规举报接口
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Resource
    private ReportMapper reportMapper;

    @PostMapping
    public Result<Report> create(@RequestBody Map<String, Object> body) {
        String targetType = (String) body.get("targetType");
        String reason = (String) body.get("reason");
        if (targetType == null || reason == null || reason.trim().isEmpty()) {
            throw new RuntimeException("举报对象与理由不能为空");
        }
        Report report = new Report();
        report.setReportUserId(UserContext.getUserId());
        report.setTargetType(targetType);
        report.setTargetId(Long.valueOf(body.get("targetId").toString()));
        report.setReason(reason);
        report.setStatus(0);
        reportMapper.insert(report);
        return Result.ok(report);
    }
}
