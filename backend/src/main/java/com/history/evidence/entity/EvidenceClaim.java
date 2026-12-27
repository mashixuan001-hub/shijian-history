package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("evidence_claim")
public class EvidenceClaim {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long eventId;
    private String claimTitle;
    private String claimContent;
    private Long authorUserId;
    private String evidenceSummary;
    private String chainTxHash;
    private Integer chainStatus;   // 0-未上链 1-已上链 2-上链失败
    private Integer supportCount;
    private Integer opposeCount;
    private Integer status;        // 0-草稿 1-已发布 2-被驳回
    private Date createTime;
    private Date updateTime;
}
