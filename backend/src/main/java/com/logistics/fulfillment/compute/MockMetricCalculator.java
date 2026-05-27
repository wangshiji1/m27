package com.logistics.fulfillment.compute;

import com.logistics.fulfillment.entity.DailyKpi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 离线指标计算示例实现：
 * 实际生产环境应替换为 Spark SQL 对 Hive 表 (ODS → DWD → DWS → ADS) 的聚合。
 * 此处用于生成示例指标，方便大屏联调。
 */
@Slf4j
@Component
public class MockMetricCalculator implements MetricCalculator {

    private static final String[] WAREHOUSES = {"北京仓", "上海仓", "广州仓", "成都仓", "武汉仓"};
    private static final String[] LINES = {"华北干线", "华东干线", "华南干线", "西部专线"};
    private static final String[] CARRIERS = {"顺丰", "京东", "中通", "圆通", "韵达"};
    private static final String[] REGIONS = {"华北", "华东", "华南", "华中", "西南", "东北", "西北"};

    @Override
    public List<DailyKpi> compute(LocalDate date) {
        Random r = new Random(date.toEpochDay());
        List<DailyKpi> list = new ArrayList<>();
        for (String w : WAREHOUSES) {
            for (String c : CARRIERS) {
                DailyKpi k = new DailyKpi();
                k.setStatDate(date);
                k.setWarehouse(w);
                k.setLine(LINES[Math.abs(r.nextInt()) % LINES.length]);
                k.setCarrier(c);
                k.setRegion(REGIONS[Math.abs(r.nextInt()) % REGIONS.length]);
                k.setOrderCount(5000L + Math.abs(r.nextInt()) % 8000);
                k.setAvgFulfillHours(18 + (r.nextInt(12) / 10.0));
                k.setP90FulfillHours(32 + (r.nextInt(8) / 10.0));
                k.setWarehouseTurnover(2.0 + (r.nextInt(30) / 10.0));
                k.setSortingErrorRate(0.003 + (r.nextInt(15) / 1000.0));
                k.setOnTimeDeliveryRate(0.9 + (r.nextInt(8) / 100.0));
                k.setCreatedAt(LocalDateTime.now());
                list.add(k);
            }
        }
        log.info("computed {} kpi records for {}", list.size(), date);
        return list;
    }
}
