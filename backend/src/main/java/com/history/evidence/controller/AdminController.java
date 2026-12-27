package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.entity.*;
import com.history.evidence.mapper.*;
import com.history.evidence.service.StatsService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理端接口（仅角色 3 管理员可访问，由拦截器校验）
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private UserMapper userMapper;
    @Resource
    private HistoryEventMapper eventMapper;
    @Resource
    private SourceMaterialMapper materialMapper;
    @Resource
    private EvidenceClaimMapper claimMapper;
    @Resource
    private ChainRecordMapper chainRecordMapper;
    @Resource
    private ReportMapper reportMapper;
    @Resource
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> map = new HashMap<>(statsService.overview());
        map.put("pendingMaterials", materialMapper.selectCount(new QueryWrapper<SourceMaterial>().eq("status", 2)));
        map.put("pendingReports", reportMapper.selectCount(new QueryWrapper<Report>().eq("status", 0)));
        map.put("dynasty", statsService.groupCount("event", "dynasty"));
        map.put("category", statsService.groupCount("event", "category"));
        map.put("chainTrend", statsService.chainTrend());
        map.put("hotEvents", statsService.hotEvents());
        map.put("recentChains", statsService.recentChains(10));
        return Result.ok(map);
    }

    // ---------- 用户管理 ----------
    @GetMapping("/users")
    public Result<Page<User>> users(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer role) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("username", keyword).or().like("real_name", keyword));
        }
        if (role != null) qw.eq("role", role);
        qw.orderByDesc("create_time");
        Page<User> p = userMapper.selectPage(new Page<>(page, size), qw);
        p.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(p);
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> userStatus(@PathVariable Long id, @RequestParam Integer status) {
        User u = userMapper.selectById(id);
        if (u == null) throw new RuntimeException("用户不存在");
        u.setStatus(status);
        userMapper.updateById(u);
        return Result.ok();
    }

    @PutMapping("/users/{id}/role")
    public Result<Void> userRole(@PathVariable Long id, @RequestParam Integer role) {
        User u = userMapper.selectById(id);
        if (u == null) throw new RuntimeException("用户不存在");
        u.setRole(role);
        userMapper.updateById(u);
        return Result.ok();
    }

    // ---------- 事件管理 ----------
    @GetMapping("/events")
    public Result<Page<HistoryEvent>> events(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String keyword) {
        QueryWrapper<HistoryEvent> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) qw.like("title", keyword);
        qw.orderByDesc("create_time");
        return Result.ok(eventMapper.selectPage(new Page<>(page, size), qw));
    }

    @PutMapping("/events/{id}/status")
    public Result<Void> eventStatus(@PathVariable Long id, @RequestParam Integer status) {
        HistoryEvent e = eventMapper.selectById(id);
        if (e == null) throw new RuntimeException("事件不存在");
        e.setStatus(status);
        eventMapper.updateById(e);
        return Result.ok();
    }

    // ---------- 史料审核 ----------
    @GetMapping("/materials")
    public Result<Page<SourceMaterial>> materials(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) Integer status) {
        QueryWrapper<SourceMaterial> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        return Result.ok(materialMapper.selectPage(new Page<>(page, size), qw));
    }

    @PutMapping("/materials/{id}/status")
    public Result<Void> materialStatus(@PathVariable Long id, @RequestParam Integer status) {
        SourceMaterial m = materialMapper.selectById(id);
        if (m == null) throw new RuntimeException("史料不存在");
        m.setStatus(status);
        materialMapper.updateById(m);
        return Result.ok();
    }

    // ---------- 观点审核 ----------
    @GetMapping("/claims")
    public Result<Page<EvidenceClaim>> claims(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Integer status) {
        QueryWrapper<EvidenceClaim> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        return Result.ok(claimMapper.selectPage(new Page<>(page, size), qw));
    }

    @PutMapping("/claims/{id}/status")
    public Result<Void> claimStatus(@PathVariable Long id, @RequestParam Integer status) {
        EvidenceClaim c = claimMapper.selectById(id);
        if (c == null) throw new RuntimeException("观点不存在");
        c.setStatus(status);
        c.setUpdateTime(new Date());
        claimMapper.updateById(c);
        return Result.ok();
    }

    // ---------- 举报处理 ----------
    @GetMapping("/reports")
    public Result<Page<Report>> reports(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) Integer status) {
        QueryWrapper<Report> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        return Result.ok(reportMapper.selectPage(new Page<>(page, size), qw));
    }

    @PutMapping("/reports/{id}/handle")
    public Result<Void> handleReport(@PathVariable Long id, @RequestParam Integer status) {
        Report r = reportMapper.selectById(id);
        if (r == null) throw new RuntimeException("举报不存在");
        r.setStatus(status);
        r.setHandleUserId(com.history.evidence.common.UserContext.getUserId());
        r.setHandleTime(new Date());
        reportMapper.updateById(r);
        return Result.ok();
    }

    // ---------- 链上存证记录 ----------
    @GetMapping("/chain-records")
    public Result<Page<ChainRecord>> chainRecords(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "15") int size) {
        return Result.ok(chainRecordMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<ChainRecord>().orderByDesc("chain_time")));
    }
}
