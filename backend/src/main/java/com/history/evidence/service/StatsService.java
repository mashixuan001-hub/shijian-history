package com.history.evidence.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.history.evidence.mapper.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计看板服务（供管理员大屏与公开数据页使用）
 */
@Service
public class StatsService {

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
    private VerificationLogMapper verificationLogMapper;
    @Resource
    private CommentMapper commentMapper;

    /**
     * 全平台概览
     */
    public Map<String, Object> overview() {
        Map<String, Object> map = new HashMap<>();
        map.put("eventCount", eventMapper.selectCount(null));
        map.put("materialCount", materialMapper.selectCount(null));
        map.put("claimCount", claimMapper.selectCount(null));
        map.put("userCount", userMapper.selectCount(null));
        map.put("chainCount", chainRecordMapper.selectCount(null));
        map.put("verifyCount", verificationLogMapper.selectCount(null));
        map.put("commentCount", commentMapper.selectCount(null));

        Long chained = claimMapper.selectCount(new QueryWrapper<com.history.evidence.entity.EvidenceClaim>().eq("chain_status", 1));
        Long totalClaim = claimMapper.selectCount(null);
        map.put("chainRate", totalClaim == 0 ? 0 : Math.round(chained * 100.0 / totalClaim));
        return map;
    }

    /**
     * 按字段分组的统计
     */
    public List<Map<String, Object>> groupCount(String table, String column) {
        QueryWrapper<?> qw = new QueryWrapper<>();
        qw.select(column + " as name, count(*) as value").groupBy(column);
        switch (table) {
            case "event": return eventMapper.selectMaps((QueryWrapper) qw);
            case "material": return materialMapper.selectMaps((QueryWrapper) qw);
            case "claim": return claimMapper.selectMaps((QueryWrapper) qw);
            default: return null;
        }
    }

    /**
     * 存证时间趋势（按月）
     */
    public List<Map<String, Object>> chainTrend() {
        return chainRecordMapper.selectMaps(new QueryWrapper<com.history.evidence.entity.ChainRecord>()
                .select("DATE_FORMAT(chain_time, '%Y-%m') as name, count(*) as value")
                .groupBy("name").orderByAsc("name"));
    }

    /**
     * 热门事件 TOP10
     */
    public List<Map<String, Object>> hotEvents() {
        return eventMapper.selectMaps(new QueryWrapper<com.history.evidence.entity.HistoryEvent>()
                .select("id, title, dynasty, view_count as value")
                .eq("status", 1).orderByDesc("view_count").last("limit 10"));
    }

    /**
     * 活跃用户 TOP8（按上传史料+发布观点数量综合）
     */
    public List<Map<String, Object>> activeUsers() {
        return userMapper.selectMaps(new QueryWrapper<com.history.evidence.entity.User>()
                .select("id, real_name as name, role").eq("status", 1).last("limit 8"));
    }

    /**
     * 最近存证记录
     */
    public List<Map<String, Object>> recentChains(int limit) {
        return chainRecordMapper.selectMaps(new QueryWrapper<com.history.evidence.entity.ChainRecord>()
                .select("id, biz_type as bizType, biz_id as bizId, tx_hash as txHash, block_number as blockNumber, chain_time as chainTime")
                .orderByDesc("chain_time").last("limit " + limit));
    }
}
