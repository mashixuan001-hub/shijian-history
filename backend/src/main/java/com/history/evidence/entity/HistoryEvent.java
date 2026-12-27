package com.history.evidence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("history_event")
public class HistoryEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String dynasty;
    private String startYear;
    private String endYear;
    private String location;
    private String category;
    private String summary;
    private String background;
    private Integer viewCount;
    private Integer status;
    private Long createUserId;
    private Date createTime;
}
