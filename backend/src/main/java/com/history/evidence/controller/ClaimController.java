package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.*;
import com.history.evidence.mapper.*;
import com.history.evidence.service.BlockchainService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 考据观点接口（发布、上链、证据链可视化、支持/反对）
 */
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    @Resource
    private EvidenceClaimMapper claimMapper;
    @Resource
    private ClaimEvidenceRelMapper relMapper;
    @Resource
    private SourceMaterialMapper materialMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private BlockchainService blockchainService;

    /**
     * 发布考据观点（可携带证据关联，可选自动上链）
     * body: {eventId, claimTitle, claimContent, evidenceSummary, materialIds:[...], evidenceTypes:[...], autoChain:true}
     */
    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) throws Exception {
        Long eventId = Long.valueOf(body.get("eventId").toString());
        String title = (String) body.get("claimTitle");
        String content = (String) body.get("claimContent");
        if (!StringUtils.hasText(title) || !StringUtils.hasText(content)) {
            throw new RuntimeException("观点标题与内容不能为空");
        }
        Integer role = UserContext.getRole();
        if (role != 2 && role != 3) {
            throw new RuntimeException("仅考据撰稿人可发布观点（管理员除外）");
        }
        EvidenceClaim claim = new EvidenceClaim();
        claim.setEventId(eventId);
        claim.setClaimTitle(title);
        claim.setClaimContent(content);
        claim.setEvidenceSummary((String) body.get("evidenceSummary"));
        claim.setAuthorUserId(UserContext.getUserId());
        claim.setSupportCount(0);
        claim.setOpposeCount(0);
        claim.setStatus(1);
        claim.setChainStatus(0);
        claimMapper.insert(claim);

        // 证据关联
        List<Number> materialIds = (List<Number>) body.get("materialIds");
        List<Number> evidenceTypes = (List<Number>) body.get("evidenceTypes");
        if (materialIds != null) {
            for (int i = 0; i < materialIds.size(); i++) {
                ClaimEvidenceRel rel = new ClaimEvidenceRel();
                rel.setClaimId(claim.getId());
                rel.setMaterialId(materialIds.get(i).longValue());
                rel.setEvidenceType(evidenceTypes != null && evidenceTypes.size() > i
                        ? evidenceTypes.get(i).intValue() : 1);
                relMapper.insert(rel);
            }
        }

        Boolean autoChain = (Boolean) body.get("autoChain");
        ChainRecord chain = null;
        if (autoChain != null && autoChain) {
            String hash = blockchainService.sha256((claim.getClaimTitle() + claim.getClaimContent()).getBytes("UTF-8"));
            chain = blockchainService.storeEvidence("CLAIM", claim.getId(), hash);
            claim.setChainTxHash(chain.getTxHash());
            claim.setChainStatus(1);
            claimMapper.updateById(claim);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("claim", claim);
        map.put("chain", chain);
        return Result.ok(map);
    }

    /**
     * 观点列表（按事件/关键词）
     */
    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) Long eventId,
                                            @RequestParam(required = false) String keyword) {
        QueryWrapper<EvidenceClaim> qw = new QueryWrapper<>();
        qw.eq("status", 1);
        if (eventId != null) qw.eq("event_id", eventId);
        if (StringUtils.hasText(keyword)) qw.like("claim_title", keyword);
        qw.orderByDesc("chain_status").orderByDesc("support_count");
        Page<EvidenceClaim> p = claimMapper.selectPage(new Page<>(page, size), qw);
        Map<String, Object> map = new HashMap<>();
        map.put("total", p.getTotal());
        map.put("records", p.getRecords());
        return Result.ok(map);
    }

    /**
     * 观点详情（含作者、关联史料、链上存证）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        EvidenceClaim claim = claimMapper.selectById(id);
        if (claim == null) throw new RuntimeException("观点不存在");
        User author = userMapper.selectById(claim.getAuthorUserId());
        if (author != null) author.setPassword(null);
        List<ClaimEvidenceRel> rels = relMapper.selectList(new QueryWrapper<ClaimEvidenceRel>().eq("claim_id", id));
        List<Map<String, Object>> materials = new ArrayList<>();
        for (ClaimEvidenceRel rel : rels) {
            SourceMaterial m = materialMapper.selectById(rel.getMaterialId());
            if (m != null) {
                Map<String, Object> mm = new HashMap<>();
                mm.put("material", m);
                mm.put("evidenceType", rel.getEvidenceType());
                materials.add(mm);
            }
        }
        ChainRecord chain = blockchainService.findOnChain("CLAIM", id);
        Map<String, Object> map = new HashMap<>();
        map.put("claim", claim);
        map.put("author", author);
        map.put("evidences", materials);
        map.put("chain", chain);
        return Result.ok(map);
    }

    /**
     * 证据链可视化数据（ECharts 关系图）
     * 返回 nodes:[{id,name,category}], links:[{source,target,type}]
     */
    @GetMapping("/{id}/evidence-chain")
    public Result<Map<String, Object>> evidenceChain(@PathVariable Long id) {
        EvidenceClaim claim = claimMapper.selectById(id);
        if (claim == null) throw new RuntimeException("观点不存在");

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();

        Map<String, Object> claimNode = new HashMap<>();
        claimNode.put("id", "claim-" + claim.getId());
        claimNode.put("name", claim.getClaimTitle().length() > 12 ? claim.getClaimTitle().substring(0, 12) + "…" : claim.getClaimTitle());
        claimNode.put("category", 0);
        claimNode.put("symbolSize", 46);
        claimNode.put("chain", claim.getChainStatus() == 1);
        nodes.add(claimNode);

        User author = userMapper.selectById(claim.getAuthorUserId());
        if (author != null) {
            Map<String, Object> authorNode = new HashMap<>();
            authorNode.put("id", "user-" + author.getId());
            authorNode.put("name", author.getRealName());
            authorNode.put("category", 1);
            authorNode.put("symbolSize", 28);
            nodes.add(authorNode);
            Map<String, Object> l1 = new HashMap<>();
            l1.put("source", "user-" + author.getId());
            l1.put("target", "claim-" + claim.getId());
            l1.put("type", "作者");
            links.add(l1);
        }

        List<ClaimEvidenceRel> rels = relMapper.selectList(new QueryWrapper<ClaimEvidenceRel>().eq("claim_id", id));
        for (ClaimEvidenceRel rel : rels) {
            SourceMaterial m = materialMapper.selectById(rel.getMaterialId());
            if (m == null) continue;
            String nid = "mat-" + m.getId();
            Map<String, Object> node = new HashMap<>();
            node.put("id", nid);
            node.put("name", (m.getSourceBook() == null ? "" : m.getSourceBook() + "·") + m.getTitle());
            node.put("category", rel.getEvidenceType() + 1); // 1直接->2, 2间接->3, 3反证->4
            node.put("symbolSize", rel.getEvidenceType() == 1 ? 36 : 30);
            node.put("sha", m.getFileSha256() != null ? m.getFileSha256().substring(0, 12) + "…" : "");
            nodes.add(node);
            Map<String, Object> link = new HashMap<>();
            link.put("source", nid);
            link.put("target", "claim-" + claim.getId());
            link.put("type", rel.getEvidenceType() == 1 ? "直接证据" : (rel.getEvidenceType() == 2 ? "间接证据" : "反证"));
            links.add(link);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("nodes", nodes);
        map.put("links", links);
        map.put("categories", new String[]{"考据观点", "考据人", "直接证据", "间接证据", "反证"});
        return Result.ok(map);
    }

    /**
     * 观点单独上链
     */
    @PostMapping("/{id}/chain")
    public Result<ChainRecord> chain(@PathVariable Long id) throws Exception {
        EvidenceClaim claim = claimMapper.selectById(id);
        if (claim == null) throw new RuntimeException("观点不存在");
        if (claim.getChainStatus() == 1) {
            ChainRecord exist = blockchainService.findOnChain("CLAIM", id);
            if (exist != null) return Result.ok(exist);
        }
        String hash = blockchainService.sha256((claim.getClaimTitle() + claim.getClaimContent()).getBytes("UTF-8"));
        ChainRecord record = blockchainService.storeEvidence("CLAIM", id, hash);
        claim.setChainTxHash(record.getTxHash());
        claim.setChainStatus(1);
        claimMapper.updateById(claim);
        return Result.ok(record);
    }

    @PostMapping("/{id}/support")
    public Result<Void> support(@PathVariable Long id) {
        EvidenceClaim claim = claimMapper.selectById(id);
        claim.setSupportCount(claim.getSupportCount() + 1);
        claimMapper.updateById(claim);
        return Result.ok();
    }

    @PostMapping("/{id}/oppose")
    public Result<Void> oppose(@PathVariable Long id) {
        EvidenceClaim claim = claimMapper.selectById(id);
        claim.setOpposeCount(claim.getOpposeCount() + 1);
        claimMapper.updateById(claim);
        return Result.ok();
    }
}
