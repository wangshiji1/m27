package com.logistics.fulfillment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ads_daily_kpi")
public class DailyKpi {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate statDate;

    private String warehouse;

    private String line;

    private String carrier;

    private String region;

    private Long orderCount;

    private Double avgFulfillHours;

    private Double p90FulfillHours;

    private Double warehouseTurnover;

    private Double sortingErrorRate;

    private Double onTimeDeliveryRate;

    private LocalDateTime createdAt;
}
