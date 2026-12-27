package com.history.evidence.controller;

import com.history.evidence.common.Result;
import com.history.evidence.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 统计公开接口（首页大屏 / 管理端看板共用）
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Resource
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/dynasty")
    public Result<List<Map<String, Object>>> dynasty() {
        return Result.ok(statsService.groupCount("event", "dynasty"));
    }

    @GetMapping("/category")
    public Result<List<Map<String, Object>>> category() {
        return Result.ok(statsService.groupCount("event", "category"));
    }

    @GetMapping("/source-type")
    public Result<List<Map<String, Object>>> sourceType() {
        return Result.ok(statsService.groupCount("material", "source_type"));
    }

    @GetMapping("/chain-trend")
    public Result<List<Map<String, Object>>> chainTrend() {
        return Result.ok(statsService.chainTrend());
    }

    @GetMapping("/hot-events")
    public Result<List<Map<String, Object>>> hotEvents() {
        return Result.ok(statsService.hotEvents());
    }

    @GetMapping("/active-users")
    public Result<List<Map<String, Object>>> activeUsers() {
        return Result.ok(statsService.activeUsers());
    }

    @GetMapping("/recent-chains")
    public Result<List<Map<String, Object>>> recentChains() {
        return Result.ok(statsService.recentChains(8));
    }
}
