package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("claim_evidence_rel")
public class ClaimEvidenceRel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long claimId;
    private Long materialId;
    private Integer evidenceType;  // 1-直接证据 2-间接证据 3-反证
    private Date createTime;
}
