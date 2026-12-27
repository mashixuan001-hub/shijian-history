package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("chain_record")
public class ChainRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String bizType;    // MATERIAL / CLAIM
    private Long bizId;
    private String contentHash;
    private String txHash;
    private Long blockNumber;
    private Date chainTime;
    private Integer chainStatus;
}
