package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.ChainRecord;
import com.history.evidence.entity.SourceMaterial;
import com.history.evidence.mapper.SourceMaterialMapper;
import com.history.evidence.service.BlockchainService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.*;

/**
 * 史料来源接口（上传、上链、列表）
 */
@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    @Resource
    private SourceMaterialMapper materialMapper;
    @Resource
    private BlockchainService blockchainService;

    @Value("${app.upload-dir:./files}")
    private String uploadDir;

    private String resolveUploadDir() {
        File d = new File(uploadDir);
        if (!d.isAbsolute()) {
            d = new File(System.getProperty("user.dir"), uploadDir);
        }
        return d.getAbsolutePath();
    }

    /**
     * 上传史料：文件 + 元数据，计算SHA256，默认自动上链存证
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam Long eventId,
                                              @RequestParam String title,
                                              @RequestParam String sourceType,
                                              @RequestParam(required = false) String sourceBook,
                                              @RequestParam(required = false) String author,
                                              @RequestParam(required = false) String contentExcerpt) throws Exception {
        if (file.isEmpty()) throw new RuntimeException("请选择文件");
        String dirPath = resolveUploadDir();
        File dir = new File(dirPath);
        if (!dir.exists()) dir.mkdirs();
        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
        File dest = new File(dir, fileName);
        // 使用输入流复制，规避 Windows 下 Tomcat multipart 临时文件不可靠的问题
        try (java.io.InputStream in = file.getInputStream()) {
            java.nio.file.Files.copy(in, dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        byte[] fileBytes = java.nio.file.Files.readAllBytes(dest.toPath());
        String sha = blockchainService.sha256(fileBytes);

        SourceMaterial m = new SourceMaterial();
        m.setEventId(eventId);
        m.setTitle(StringUtils.hasText(title) ? title : original);
        m.setSourceType(StringUtils.hasText(sourceType) ? sourceType : "史书");
        m.setSourceBook(sourceBook);
        m.setAuthor(author);
        m.setContentExcerpt(contentExcerpt);
        m.setFileUrl("/files/" + fileName);
        m.setFileSha256(sha);
        m.setUploadUserId(UserContext.getUserId());
        m.setStatus(1);
        materialMapper.insert(m);

        // 自动上链存证
        ChainRecord record = blockchainService.storeEvidence("MATERIAL", m.getId(), sha);
        Map<String, Object> map = new HashMap<>();
        map.put("material", m);
        map.put("chainRecord", record);
        return Result.ok(map);
    }

    /**
     * 史料列表（按事件/类型筛选）
     */
    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) Long eventId,
                                            @RequestParam(required = false) String sourceType) {
        QueryWrapper<SourceMaterial> qw = new QueryWrapper<>();
        qw.eq("status", 1);
        if (eventId != null) qw.eq("event_id", eventId);
        if (StringUtils.hasText(sourceType)) qw.eq("source_type", sourceType);
        qw.orderByDesc("create_time");
        Page<SourceMaterial> p = materialMapper.selectPage(new Page<>(page, size), qw);
        Map<String, Object> map = new HashMap<>();
        map.put("total", p.getTotal());
        map.put("records", p.getRecords());
        return Result.ok(map);
    }

    /**
     * 史料详情（含链上存证信息）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        SourceMaterial m = materialMapper.selectById(id);
        if (m == null) throw new RuntimeException("史料不存在");
        ChainRecord chain = blockchainService.findOnChain("MATERIAL", m.getId());
        Map<String, Object> map = new HashMap<>();
        map.put("material", m);
        map.put("chain", chain);
        return Result.ok(map);
    }

    /**
     * 单独补上链
     */
    @PostMapping("/{id}/chain")
    public Result<ChainRecord> chain(@PathVariable Long id) throws Exception {
        SourceMaterial m = materialMapper.selectById(id);
        if (m == null) throw new RuntimeException("史料不存在");
        ChainRecord exist = blockchainService.findOnChain("MATERIAL", id);
        if (exist != null) return Result.ok(exist);
        ChainRecord record = blockchainService.storeEvidence("MATERIAL", id, m.getFileSha256());
        return Result.ok(record);
    }
}
