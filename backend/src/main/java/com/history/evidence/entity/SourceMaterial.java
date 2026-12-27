package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("source_material")
public class SourceMaterial {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long eventId;
    private String title;
    private String sourceType;
    private String sourceBook;
    private String author;
    private String contentExcerpt;
    private String fileUrl;
    private String fileSha256;
    private Long uploadUserId;
    private Integer status;   // 1-正常 2-待审 3-驳回
    private Date createTime;
}
