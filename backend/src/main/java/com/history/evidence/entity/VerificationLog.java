package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("verification_log")
public class VerificationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long materialId;
    private String fileHash;
    private Integer verifyResult;  // 1-未被篡改 0-已被篡改
    private Long operatorId;
    private String chainTxHash;
    private Date verifyTime;
}
