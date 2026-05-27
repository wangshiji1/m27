package com.logistics.fulfillment.compute;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.fulfillment.entity.DailyKpi;
import com.logistics.fulfillment.ingestion.DataSanitizer;
import com.logistics.fulfillment.mapper.DailyKpiMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 指标计算任务调度服务：由调度器触发（Airflow / DolphinScheduler / 本地 Cron）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComputeService {

    private final MetricCalculator calculator;
    private final DailyKpiMapper kpiMapper;
    private final DataSanitizer dataSanitizer;

    public int runDaily(LocalDate date) {
        kpiMapper.delete(new LambdaQueryWrapper<DailyKpi>()
                .eq(DailyKpi::getStatDate, date));
        List<DailyKpi> rawList = calculator.compute(date);
        List<DailyKpi> sanitizedList = dataSanitizer.filterInvalidTimestamp(rawList);
        for (DailyKpi k : sanitizedList) {
            kpiMapper.insert(k);
        }
        log.info("runDaily {} inserted {} rows (raw: {}, rejected: {})",
                date, sanitizedList.size(), rawList.size(), rawList.size() - sanitizedList.size());
        return sanitizedList.size();
    }
}
