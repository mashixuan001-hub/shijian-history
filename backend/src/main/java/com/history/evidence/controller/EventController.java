package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.entity.EvidenceClaim;
import com.history.evidence.entity.HistoryEvent;
import com.history.evidence.entity.SourceMaterial;
import com.history.evidence.mapper.EvidenceClaimMapper;
import com.history.evidence.mapper.HistoryEventMapper;
import com.history.evidence.mapper.SourceMaterialMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 历史事件接口
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    @Resource
    private HistoryEventMapper eventMapper;
    @Resource
    private SourceMaterialMapper materialMapper;
    @Resource
    private EvidenceClaimMapper claimMapper;

    /**
     * 事件分页列表：支持关键词/朝代/分类筛选
     */
    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "9") int size,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String dynasty,
                                            @RequestParam(required = false) String category) {
        QueryWrapper<HistoryEvent> qw = new QueryWrapper<>();
        qw.eq("status", 1);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("title", keyword).or().like("summary", keyword).or().like("background", keyword));
        }
        if (StringUtils.hasText(dynasty)) qw.like("dynasty", dynasty);
        if (StringUtils.hasText(category)) qw.eq("category", category);
        qw.orderByDesc("view_count");
        Page<HistoryEvent> p = eventMapper.selectPage(new Page<>(page, size), qw);
        Map<String, Object> map = new HashMap<>();
        map.put("total", p.getTotal());
        map.put("records", p.getRecords());
        return Result.ok(map);
    }

    /**
     * 事件详情（含史料列表、考据观点数、浏览量自增）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        HistoryEvent event = eventMapper.selectById(id);
        if (event == null) throw new RuntimeException("事件不存在");
        event.setViewCount(event.getViewCount() + 1);
        eventMapper.updateById(event);
        List<SourceMaterial> materials = materialMapper.selectList(
                new QueryWrapper<SourceMaterial>().eq("event_id", id).eq("status", 1).last("limit 30"));
        List<EvidenceClaim> claims = claimMapper.selectList(
                new QueryWrapper<EvidenceClaim>().eq("event_id", id).eq("status", 1).orderByDesc("chain_status").orderByDesc("support_count"));
        Map<String, Object> map = new HashMap<>();
        map.put("event", event);
        map.put("materials", materials);
        map.put("claims", claims);
        return Result.ok(map);
    }

    /**
     * 新建事件（撰稿人/管理员）
     */
    @PostMapping
    public Result<HistoryEvent> create(@RequestBody HistoryEvent event) {
        if (!StringUtils.hasText(event.getTitle())) throw new RuntimeException("事件名称不能为空");
        event.setId(null);
        event.setViewCount(0);
        event.setStatus(1);
        event.setCreateUserId(com.history.evidence.common.UserContext.getUserId());
        eventMapper.insert(event);
        return Result.ok(event);
    }

    /**
     * 各朝代事件数量（时间轴用）
     */
    @GetMapping("/timeline")
    public Result<List<Map<String, Object>>> timeline() {
        List<Map<String, Object>> list = eventMapper.selectMaps(new QueryWrapper<HistoryEvent>()
                .select("dynasty as name, count(*) as value").eq("status", 1).groupBy("dynasty").orderByAsc("name"));
        return Result.ok(list);
    }
}
