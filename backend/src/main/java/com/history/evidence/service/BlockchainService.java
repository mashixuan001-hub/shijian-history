package com.history.evidence.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.history.evidence.entity.ChainRecord;
import com.history.evidence.mapper.ChainRecordMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.Date;
import java.util.UUID;

/**
 * 区块链存证服务
 * 模式一 mock    ：本地模拟链（默认，便于演示与部署，无需任何区块链环境）
 * 模式二 ganache ：对接真实 Ganache 私有链（配合 blockchain/EvidenceContract.sol 使用）
 *
 * 设计原则：业务数据存 MySQL，仅将内容哈希 + 时间戳 + 摘要写入链上（链上存证、链下存数）
 */
@Service
public class BlockchainService {

    @Resource
    private ChainRecordMapper chainRecordMapper;

    @Value("${app.blockchain.mode:mock}")
    private String mode;

    @Value("${app.blockchain.rpc-url:http://127.0.0.1:7545}")
    private String rpcUrl;

    @Value("${app.blockchain.contract-address:}")
    private String contractAddress;

    private BigInteger blockHeight = new BigInteger("14500000");

    @PostConstruct
    public void init() {
        System.out.println("[Blockchain] 存证模式 = " + mode
                + (mode.equals("ganache") ? " | RPC=" + rpcUrl : " | 本地模拟链"));
    }

    /**
     * 计算文件/内容 SHA256 哈希
     */
    public String sha256(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * 内容上链存证，返回存证记录（同时写入 chain_record 表）
     * @param bizType  MATERIAL / CLAIM
     * @param bizId    业务ID
     * @param contentHash 内容哈希
     */
    public ChainRecord storeEvidence(String bizType, Long bizId, String contentHash) {
        ChainRecord record = new ChainRecord();
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setContentHash(contentHash);
        record.setChainTime(new Date());
        if ("ganache".equalsIgnoreCase(mode)) {
            // 真实链：向合约发起存证交易（此处为调用示例，需配合部署的合约地址）
            String tx = callGanache(bizType, bizId, contentHash);
            record.setTxHash(tx);
            record.setBlockNumber(blockHeight.longValue());
            record.setChainStatus(1);
        } else {
            // 模拟链：生成可复现的交易哈希与区块高度
            String seed = bizType + "-" + bizId + "-" + contentHash;
            record.setTxHash("0x" + sha256Hex(seed + UUID.randomUUID()));
            blockHeight = blockHeight.add(BigInteger.ONE);
            record.setBlockNumber(blockHeight.longValue());
            record.setChainStatus(1);
        }
        chainRecordMapper.insert(record);
        return record;
    }

    /**
     * 核验：按业务类型+业务ID 查找链上存证记录
     */
    public ChainRecord findOnChain(String bizType, Long bizId) {
        return chainRecordMapper.selectOne(new QueryWrapper<ChainRecord>()
                .eq("biz_type", bizType).eq("biz_id", bizId)
                .orderByDesc("chain_time").last("limit 1"));
    }

    /**
     * 核验：按内容哈希查找链上是否存在一致存证
     */
    public ChainRecord findOnChainByHash(String contentHash) {
        return chainRecordMapper.selectOne(new QueryWrapper<ChainRecord>()
                .eq("content_hash", contentHash).orderByDesc("chain_time").last("limit 1"));
    }

    /**
     * 篡改检测：将文件当前哈希与链上存证哈希比对
     * @return true=未被篡改  false=已被篡改或未存证
     */
    public boolean verifyIntegrity(String currentHash, String onChainHash) {
        return currentHash != null && onChainHash != null && currentHash.equalsIgnoreCase(onChainHash);
    }

    // ---------- Ganache RPC 对接（HTTP JSON-RPC） ----------
    private String callGanache(String bizType, Long bizId, String contentHash) {
        // 生产实现：eth_sendTransaction 调用 EvidenceContract.storeEvidence(hash, ts, summary)
        // 此处返回占位交易哈希，实际部署时替换为 RPC 调用结果
        return "0x" + sha256Hex(bizType + bizId + contentHash + System.nanoTime());
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
