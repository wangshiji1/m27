package com.logistics.fulfillment.schedule;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.Granularity;
import com.logistics.fulfillment.compute.ComputeService;
import com.logistics.fulfillment.compute.MockDataGenerator;
import com.logistics.fulfillment.report.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 定时任务：
 * - 每日凌晨 2 点：计算日指标 + 生成日报
 * - 每周一凌晨 3 点：生成周报
 * - 每月 1 号凌晨 4 点：生成月报
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledJobs {

    private final ComputeService computeService;
    private final ReportService reportService;
    private final MockDataGenerator mockDataGenerator;

    @Scheduled(cron = "${app.schedule.daily:0 0 2 * * ?}")
    public void dailyJob() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        computeService.runDaily(yesterday);
        mockDataGenerator.generateExceptionOrders(yesterday);
        FilterParams p = new FilterParams();
        p.setStartDate(yesterday);
        p.setEndDate(yesterday);
        p.setGranularity(Granularity.DAY);
        reportService.generate("DAILY", yesterday.format(DateTimeFormatter.ofPattern("yyyyMMdd")), p);
        log.info("daily job done {}", yesterday);
    }

    @Scheduled(cron = "${app.schedule.weekly:0 0 3 ? * MON}")
    public void weeklyJob() {
        LocalDate end = LocalDate.now().minusDays(1);
        LocalDate start = end.minusWeeks(1).plusDays(1);
        FilterParams p = new FilterParams();
        p.setStartDate(start);
        p.setEndDate(end);
        p.setGranularity(Granularity.WEEK);
        reportService.generate("WEEKLY",
                start.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + end.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                p);
        log.info("weekly job done");
    }

    @Scheduled(cron = "${app.schedule.monthly:0 0 4 1 * ?}")
    public void monthlyJob() {
        LocalDate now = LocalDate.now();
        LocalDate end = now.minusMonths(1).withDayOfMonth(now.minusMonths(1).lengthOfMonth());
        LocalDate start = end.withDayOfMonth(1);
        FilterParams p = new FilterParams();
        p.setStartDate(start);
        p.setEndDate(end);
        p.setGranularity(Granularity.MONTH);
        reportService.generate("MONTHLY",
                start.format(DateTimeFormatter.ofPattern("yyyyMM")),
                p);
        log.info("monthly job done");
    }
}
