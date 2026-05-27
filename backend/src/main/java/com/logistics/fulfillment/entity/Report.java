package com.logistics.fulfillment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_report")
public class Report {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reportName;

    private String reportType;

    private String period;

    private String fileUrl;

    private String fileType;

    private String status;

    private String params;

    private LocalDateTime createdAt;

    private LocalDateTime finishedAt;
}
