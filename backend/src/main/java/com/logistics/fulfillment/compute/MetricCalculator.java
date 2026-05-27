package com.logistics.fulfillment.compute;

import com.logistics.fulfillment.entity.DailyKpi;

import java.time.LocalDate;
import java.util.List;

/**
 * 指标计算接口（生产环境对接 Spark / Hive SQL）
 */
public interface MetricCalculator {
    List<DailyKpi> compute(LocalDate date);
}
