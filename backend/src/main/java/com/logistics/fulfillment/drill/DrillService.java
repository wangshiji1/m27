package com.logistics.fulfillment.drill;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.Granularity;
import com.logistics.fulfillment.entity.DailyKpi;
import com.logistics.fulfillment.mapper.DailyKpiMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 维度钻取服务
 */
@Service
@RequiredArgsConstructor
public class DrillService {

    private final DailyKpiMapper kpiMapper;

    public List<DailyKpi> query(FilterParams p) {
        LambdaQueryWrapper<DailyKpi> w = new LambdaQueryWrapper<>();
        if (p.getStartDate() != null) {
            w.ge(DailyKpi::getStatDate, p.getStartDate());
        }
        if (p.getEndDate() != null) {
            w.le(DailyKpi::getStatDate, p.getEndDate());
        }
        if (p.getWarehouse() != null && !p.getWarehouse().isEmpty()) {
            w.eq(DailyKpi::getWarehouse, p.getWarehouse());
        }
        if (p.getLine() != null && !p.getLine().isEmpty()) {
            w.eq(DailyKpi::getLine, p.getLine());
        }
        if (p.getCarrier() != null && !p.getCarrier().isEmpty()) {
            w.eq(DailyKpi::getCarrier, p.getCarrier());
        }
        if (p.getRegion() != null && !p.getRegion().isEmpty()) {
            w.eq(DailyKpi::getRegion, p.getRegion());
        }
        return kpiMapper.selectList(w);
    }

    public Map<String, Object> overview(FilterParams p) {
        List<DailyKpi> list = query(p);
        if (list.isEmpty()) {
            return emptyOverview();
        }
        long orders = Math.max(0, list.stream().mapToLong(DailyKpi::getOrderCount).sum());
        double avgFulfill = Math.max(0, list.stream().mapToDouble(DailyKpi::getAvgFulfillHours).average().orElse(0));
        double p90 = Math.max(0, list.stream().mapToDouble(DailyKpi::getP90FulfillHours).average().orElse(0));
        double err = orders == 0 ? 0 : Math.max(0, Math.min(1, list.stream().mapToDouble(k -> k.getSortingErrorRate() * k.getOrderCount()).sum() / orders));
        double onTime = orders == 0 ? 0 : Math.max(0, Math.min(1, list.stream().mapToDouble(k -> k.getOnTimeDeliveryRate() * k.getOrderCount()).sum() / orders));
        double turnover = Math.max(0, list.stream().mapToDouble(DailyKpi::getWarehouseTurnover).average().orElse(0));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orderCount", orders);
        m.put("avgFulfillHours", round2(avgFulfill));
        m.put("p90FulfillHours", round2(p90));
        m.put("sortingErrorRate", pct(err));
        m.put("onTimeDeliveryRate", pct(onTime));
        m.put("warehouseTurnover", round2(turnover));
        return m;
    }

    public List<Map<String, Object>> trend(FilterParams p) {
        List<DailyKpi> list = query(p);
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        Map<LocalDate, List<DailyKpi>> grouped = list.stream()
                .collect(Collectors.groupingBy(DailyKpi::getStatDate));
        List<Map<String, Object>> result = new ArrayList<>();
        grouped.keySet().stream().sorted().forEach(d -> {
            List<DailyKpi> ks = grouped.get(d);
            long orders = Math.max(0, ks.stream().mapToLong(DailyKpi::getOrderCount).sum());
            double avg = Math.max(0, ks.stream().mapToDouble(DailyKpi::getAvgFulfillHours).average().orElse(0));
            double onTime = orders == 0 ? 0 : Math.max(0, Math.min(1, ks.stream().mapToLong(k -> (long) (k.getOnTimeDeliveryRate() * k.getOrderCount())).sum() * 1.0 / orders));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", d.toString());
            row.put("orderCount", orders);
            row.put("avgFulfillHours", round2(avg));
            row.put("onTimeDeliveryRate", pct(onTime));
            result.add(row);
        });
        return aggregateByGranularity(result, p.getGranularity());
    }

    private List<Map<String, Object>> aggregateByGranularity(List<Map<String, Object>> days, Granularity g) {
        if (g == null || g == Granularity.DAY) return days;
        if (days.isEmpty()) return days;
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> d : days) {
            LocalDate date = LocalDate.parse((String) d.get("date"));
            String key;
            if (g == Granularity.WEEK) {
                LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                key = start.toString();
            } else {
                key = date.withDayOfMonth(1).toString();
            }
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        grouped.forEach((k, v) -> {
            long orders = Math.max(0, v.stream().mapToLong(m -> ((Number) m.get("orderCount")).longValue()).sum());
            double avg = Math.max(0, v.stream().mapToDouble(m -> ((Number) m.get("avgFulfillHours")).doubleValue()).average().orElse(0));
            double onTime = Math.max(0, Math.min(100, v.stream().mapToDouble(m -> ((Number) m.get("onTimeDeliveryRate")).doubleValue()).average().orElse(0)));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", k);
            row.put("orderCount", orders);
            row.put("avgFulfillHours", round2(avg));
            row.put("onTimeDeliveryRate", round2(onTime));
            out.add(row);
        });
        return out;
    }

    public List<Map<String, Object>> warehouse(FilterParams p) {
        List<DailyKpi> list = query(p);
        return aggregate(list, DailyKpi::getWarehouse, "warehouse");
    }

    public List<Map<String, Object>> region(FilterParams p) {
        List<DailyKpi> list = query(p);
        return aggregate(list, DailyKpi::getRegion, "region");
    }

    public List<Map<String, Object>> carrier(FilterParams p) {
        List<DailyKpi> list = query(p);
        return aggregate(list, DailyKpi::getCarrier, "carrier");
    }

    public List<Map<String, Object>> line(FilterParams p) {
        List<DailyKpi> list = query(p);
        return aggregate(list, DailyKpi::getLine, "line");
    }

    private <K> List<Map<String, Object>> aggregate(List<DailyKpi> list, java.util.function.Function<DailyKpi, K> keyFn, String keyName) {
        Map<K, List<DailyKpi>> grouped = list.stream().collect(Collectors.groupingBy(keyFn));
        List<Map<String, Object>> out = new ArrayList<>();
        grouped.forEach((k, v) -> {
            long orders = Math.max(0, v.stream().mapToLong(DailyKpi::getOrderCount).sum());
            double avg = Math.max(0, v.stream().mapToDouble(DailyKpi::getAvgFulfillHours).average().orElse(0));
            double err = orders == 0 ? 0 : Math.max(0, Math.min(1, v.stream().mapToDouble(x -> x.getSortingErrorRate() * x.getOrderCount()).sum() / orders));
            double onTime = orders == 0 ? 0 : Math.max(0, Math.min(1, v.stream().mapToLong(x -> (long) (x.getOnTimeDeliveryRate() * x.getOrderCount())).sum() * 1.0 / orders));
            double turnover = Math.max(0, v.stream().mapToDouble(DailyKpi::getWarehouseTurnover).average().orElse(0));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(keyName, k);
            row.put("orderCount", orders);
            row.put("avgFulfillHours", round2(avg));
            row.put("sortingErrorRate", pct(err));
            row.put("onTimeDeliveryRate", pct(onTime));
            row.put("warehouseTurnover", round2(turnover));
            out.add(row);
        });
        out.sort((a, b) -> Long.compare(((Number) b.get("orderCount")).longValue(), ((Number) a.get("orderCount")).longValue()));
        return out;
    }

    private Map<String, Object> emptyOverview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orderCount", 0);
        m.put("avgFulfillHours", 0);
        m.put("p90FulfillHours", 0);
        m.put("sortingErrorRate", 0);
        m.put("onTimeDeliveryRate", 0);
        m.put("warehouseTurnover", 0);
        return m;
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private double pct(double v) { return Math.round(v * 10000.0) / 100.0; }
}
