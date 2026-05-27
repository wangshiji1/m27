package com.logistics.fulfillment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dwd_exception_order")
public class ExceptionOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderId;

    private String warehouse;

    private String carrier;

    private String region;

    private String exceptionType;

    private String exceptionLevel;

    private LocalDateTime happenTime;

    private LocalDate statDate;

    private LocalDateTime createdAt;
}
