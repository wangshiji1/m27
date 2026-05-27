package com.logistics.fulfillment.compute;

import com.logistics.fulfillment.entity.DailyKpi;
import com.logistics.fulfillment.entity.ExceptionOrder;
import com.logistics.fulfillment.mapper.ExceptionOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 生成异常工单测试数据（便于大屏和归因分析调试）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MockDataGenerator {

    private static final String[] WAREHOUSES = {"北京仓", "上海仓", "广州仓", "成都仓", "武汉仓"};
    private static final String[] CARRIERS = {"顺丰", "京东", "中通", "圆通", "韵达"};
    private static final String[] REGIONS = {"华北", "华东", "华南", "华中", "西南", "东北", "西北"};
    private static final String[] EXCEPTION_TYPES = {"分拣错误", "配送延误", "包装破损", "丢失", "库存不足", "其他"};
    private static final String[] EXCEPTION_LEVELS = {"一般", "严重", "致命"};
    private static final double[] TYPE_PROBS = {0.35, 0.25, 0.15, 0.08, 0.12, 0.05};
    private static final double[] LEVEL_PROBS = {0.7, 0.25, 0.05};

    private final ExceptionOrderMapper exceptionOrderMapper;

    public int generateExceptionOrders(LocalDate date) {
        Random r = new Random(date.toEpochDay() + 12345);
        List<ExceptionOrder> list = new ArrayList<>();
        int total = 150 + Math.abs(r.nextInt()) % 250;
        for (int i = 0; i < total; i++) {
            ExceptionOrder e = new ExceptionOrder();
            e.setOrderId("EX" + date.toEpochDay() + String.format("%06d", i));
            e.setWarehouse(WAREHOUSES[Math.abs(r.nextInt()) % WAREHOUSES.length]);
            e.setCarrier(CARRIERS[Math.abs(r.nextInt()) % CARRIERS.length]);
            e.setRegion(REGIONS[Math.abs(r.nextInt()) % REGIONS.length]);
            e.setExceptionType(pickByProb(r, EXCEPTION_TYPES, TYPE_PROBS));
            e.setExceptionLevel(pickByProb(r, EXCEPTION_LEVELS, LEVEL_PROBS));
            int hour = Math.abs(r.nextInt()) % 24;
            int minute = Math.abs(r.nextInt()) % 60;
            e.setHappenTime(LocalDateTime.of(date.getYear(), date.getMonth(), date.getDayOfMonth(), hour, minute));
            e.setStatDate(date);
            e.setCreatedAt(LocalDateTime.now());
            list.add(e);
        }
        for (ExceptionOrder e : list) {
            exceptionOrderMapper.insert(e);
        }
        log.info("generated {} exception orders for {}", list.size(), date);
        return list.size();
    }

    private String pickByProb(Random r, String[] values, double[] probs) {
        double p = r.nextDouble();
        double sum = 0;
        for (int i = 0; i < probs.length; i++) {
            sum += probs[i];
            if (p <= sum) return values[i];
        }
        return values[values.length - 1];
    }
}
