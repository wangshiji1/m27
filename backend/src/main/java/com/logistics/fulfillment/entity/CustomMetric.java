package com.logistics.fulfillment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("custom_metric")
public class CustomMetric {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String metricCode;

    private String metricName;

    private String metricExpr;

    private String metricUnit;

    private String dimensionFields;

    private String filterCond;

    private String chartType;

    private String createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
