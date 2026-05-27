package com.logistics.fulfillment.analysis;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.entity.ExceptionOrder;
import com.logistics.fulfillment.mapper.ExceptionOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 异常工单归因分析服务
 * - 按异常类型统计占比
 * - 按仓库/承运商/区域/级别维度钻取
 * - 趋势分析
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExceptionAnalysisService {

    private final ExceptionOrderMapper exceptionMapper;

    public Map<String, Object> overview(FilterParams p) {
        List<ExceptionOrder> list = query(p);
        Map<String, Object> res = new LinkedHashMap<>();
        int total = list.size();
        res.put("totalCount", total);
        Map<String, Long> typeCount = list.stream()
                .collect(Collectors.groupingBy(ExceptionOrder::getExceptionType, Collectors.counting()));
        List<Map<String, Object>> typeList = new ArrayList<>();
        typeCount.forEach((type, count) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("exceptionType", type);
            m.put("count", count);
            m.put("ratio", round2(count * 100.0 / (total == 0 ? 1 : total)));
            typeList.add(m);
        });
        typeList.sort((a, b) -> Long.compare(((Number) b.get("count")).longValue(), ((Number) a.get("count")).longValue()));
        res.put("typeDistribution", typeList);

        Map<String, Long> levelCount = list.stream()
                .collect(Collectors.groupingBy(ExceptionOrder::getExceptionLevel, Collectors.counting()));
        res.put("levelDistribution", levelCount);
        return res;
    }

    public List<Map<String, Object>> byWarehouse(FilterParams p) {
        List<ExceptionOrder> list = query(p);
        return aggregate(list, ExceptionOrder::getWarehouse, "warehouse");
    }

    public List<Map<String, Object>> byCarrier(FilterParams p) {
        List<ExceptionOrder> list = query(p);
        return aggregate(list, ExceptionOrder::getCarrier, "carrier");
    }

    public List<Map<String, Object>> byRegion(FilterParams p) {
        List<ExceptionOrder> list = query(p);
        return aggregate(list, ExceptionOrder::getRegion, "region");
    }

    public List<Map<String, Object>> trend(FilterParams p) {
        List<ExceptionOrder> list = query(p);
        Map<String, List<ExceptionOrder>> grouped = list.stream()
                .collect(Collectors.groupingBy(e -> e.getStatDate().toString()));
        List<Map<String, Object>> out = new ArrayList<>();
        grouped.keySet().stream().sorted().forEach(date -> {
            List<ExceptionOrder> items = grouped.get(date);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", date);
            row.put("exceptionCount", items.size());
            Map<String, Long> typeCount = items.stream()
                    .collect(Collectors.groupingBy(ExceptionOrder::getExceptionType, Collectors.counting()));
            row.put("types", typeCount);
            out.add(row);
        });
        return out;
    }

    private <K> List<Map<String, Object>> aggregate(List<ExceptionOrder> list,
                                                     java.util.function.Function<ExceptionOrder, K> keyFn, String keyName) {
        Map<K, List<ExceptionOrder>> grouped = list.stream().collect(Collectors.groupingBy(keyFn));
        List<Map<String, Object>> out = new ArrayList<>();
        grouped.forEach((k, items) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(keyName, k == null ? "未知" : k);
            row.put("exceptionCount", items.size());
            Map<String, Long> typeCount = items.stream()
                    .collect(Collectors.groupingBy(ExceptionOrder::getExceptionType, Collectors.counting()));
            row.put("typeDistribution", typeCount);
            out.add(row);
        });
        out.sort((a, b) -> Long.compare(((Number) b.get("exceptionCount")).longValue(), ((Number) a.get("exceptionCount")).longValue()));
        return out;
    }

    private List<ExceptionOrder> query(FilterParams p) {
        LambdaQueryWrapper<ExceptionOrder> w = new LambdaQueryWrapper<>();
        if (p.getStartDate() != null) w.ge(ExceptionOrder::getStatDate, p.getStartDate());
        if (p.getEndDate() != null) w.le(ExceptionOrder::getStatDate, p.getEndDate());
        if (p.getWarehouse() != null && !p.getWarehouse().isEmpty()) w.eq(ExceptionOrder::getWarehouse, p.getWarehouse());
        if (p.getCarrier() != null && !p.getCarrier().isEmpty()) w.eq(ExceptionOrder::getCarrier, p.getCarrier());
        if (p.getRegion() != null && !p.getRegion().isEmpty()) w.eq(ExceptionOrder::getRegion, p.getRegion());
        return exceptionMapper.selectList(w);
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}
