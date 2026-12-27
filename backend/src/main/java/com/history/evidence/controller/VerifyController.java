package com.history.evidence.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.history.evidence.common.Result;
import com.history.evidence.common.UserContext;
import com.history.evidence.entity.ChainRecord;
import com.history.evidence.entity.VerificationLog;
import com.history.evidence.mapper.ChainRecordMapper;
import com.history.evidence.mapper.VerificationLogMapper;
import com.history.evidence.service.BlockchainService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 档案核验接口：上传文件 -> 计算哈希 -> 与链上存证比对
 */
@RestController
@RequestMapping("/api/verify")
public class VerifyController {

    @Resource
    private BlockchainService blockchainService;
    @Resource
    private VerificationLogMapper verificationLogMapper;
    @Resource
    private ChainRecordMapper chainRecordMapper;

    /**
     * 核验文件是否被篡改
     */
    @PostMapping
    public Result<Map<String, Object>> verify(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) throw new RuntimeException("请选择文件");
        String currentHash = blockchainService.sha256(file.getBytes());
        ChainRecord onChain = blockchainService.findOnChainByHash(currentHash);

        int result;
        String message;
        if (onChain != null) {
            result = 1;
            message = "核验通过：文件哈希与链上存证一致，未被篡改";
        } else {
            // 未找到相同哈希：可能被篡改，或从未存证
            result = 0;
            message = "未在链上发现与该文件一致的存证记录：文件可能已被篡改，或该文件从未进行存证";
        }

        VerificationLog log = new VerificationLog();
        log.setMaterialId(onChain != null ? onChain.getBizId() : 0L);
        log.setFileHash(currentHash);
        log.setVerifyResult(result);
        log.setOperatorId(UserContext.getUserId());
        log.setChainTxHash(onChain != null ? onChain.getTxHash() : null);
        verificationLogMapper.insert(log);

        Map<String, Object> map = new HashMap<>();
        map.put("currentHash", currentHash);
        map.put("onChainHash", onChain != null ? onChain.getContentHash() : null);
        map.put("chainTxHash", onChain != null ? onChain.getTxHash() : null);
        map.put("blockNumber", onChain != null ? onChain.getBlockNumber() : null);
        map.put("chainTime", onChain != null ? onChain.getChainTime() : null);
        map.put("verifyResult", result);
        map.put("message", message);
        return Result.ok(map);
    }

    /**
     * 核验历史（当前用户）
     */
    @GetMapping("/history")
    public Result<Page<VerificationLog>> history(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        Page<VerificationLog> p = verificationLogMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<VerificationLog>().eq("operator_id", UserContext.getUserId()).orderByDesc("verify_time"));
        return Result.ok(p);
    }
}
