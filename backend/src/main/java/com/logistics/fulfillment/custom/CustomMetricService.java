package com.logistics.fulfillment.custom;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.entity.CustomMetric;
import com.logistics.fulfillment.entity.DailyKpi;
import com.logistics.fulfillment.mapper.CustomMetricMapper;
import com.logistics.fulfillment.mapper.DailyKpiMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自定义指标配置与计算引擎
 * - 指标元数据 CRUD
 * - 表达式求值（Nashorn JS 引擎）
 * - 按自定义维度聚合
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomMetricService {

    private final CustomMetricMapper metricMapper;
    private final DailyKpiMapper kpiMapper;

    private static final Set<String> ALLOWED_FIELDS = new HashSet<>(Arrays.asList(
            "orderCount", "avgFulfillHours", "p90FulfillHours",
            "warehouseTurnover", "sortingErrorRate", "onTimeDeliveryRate"
    ));

    public List<CustomMetric> list() {
        return metricMapper.selectList(null);
    }

    public CustomMetric get(Long id) {
        return metricMapper.selectById(id);
    }

    public CustomMetric create(CustomMetric metric) {
        metricMapper.insert(metric);
        return metric;
    }

    public CustomMetric update(CustomMetric metric) {
        metricMapper.updateById(metric);
        return metric;
    }

    public void delete(Long id) {
        metricMapper.deleteById(id);
    }

    /**
     * 按自定义指标配置计算结果
     */
    public Map<String, Object> compute(Long id, FilterParams p) {
        CustomMetric metric = metricMapper.selectById(id);
        if (metric == null) {
            throw new IllegalArgumentException("指标不存在");
        }
        List<DailyKpi> kpiList = queryKpi(p);
        if (kpiList.isEmpty()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("metricCode", metric.getMetricCode());
            m.put("metricName", metric.getMetricName());
            m.put("unit", metric.getMetricUnit());
            m.put("chartType", metric.getChartType());
            m.put("data", new ArrayList<>());
            return m;
        }

        String[] dims = metric.getDimensionFields() == null
                ? new String[]{"statDate"}
                : metric.getDimensionFields().split(",");

        Map<String, List<DailyKpi>> grouped = groupByDimensions(kpiList, dims);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map.Entry<String, List<DailyKpi>> entry : grouped.entrySet()) {
            List<DailyKpi> items = entry.getValue();
            Map<String, Object> agg = aggregateFields(items);
            Object value = evaluate(metric.getMetricExpr(), agg);
            Map<String, Object> row = new LinkedHashMap<>();
            String[] keys = entry.getKey().split("\\|");
            for (int i = 0; i < dims.length; i++) {
                row.put(dims[i].trim(), i < keys.length ? keys[i] : "");
            }
            row.put("value", value);
            result.add(row);
        }

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("metricCode", metric.getMetricCode());
        m.put("metricName", metric.getMetricName());
        m.put("unit", metric.getMetricUnit());
        m.put("chartType", metric.getChartType());
        m.put("dimensions", dims);
        m.put("data", result);
        return m;
    }

    private Map<String, List<DailyKpi>> groupByDimensions(List<DailyKpi> list, String[] dims) {
        Map<String, List<DailyKpi>> grouped = new LinkedHashMap<>();
        for (DailyKpi k : list) {
            String key = Arrays.stream(dims).map(d -> {
                d = d.trim();
                switch (d) {
                    case "statDate": return k.getStatDate() == null ? "" : k.getStatDate().toString();
                    case "warehouse": return k.getWarehouse() == null ? "" : k.getWarehouse();
                    case "carrier": return k.getCarrier() == null ? "" : k.getCarrier();
                    case "region": return k.getRegion() == null ? "" : k.getRegion();
                    case "line": return k.getLine() == null ? "" : k.getLine();
                    default: return "";
                }
            }).collect(Collectors.joining("|"));
            grouped.computeIfAbsent(key, k2 -> new ArrayList<>()).add(k);
        }
        return grouped;
    }

    private Map<String, Object> aggregateFields(List<DailyKpi> items) {
        Map<String, Object> m = new HashMap<>();
        long orderCount = items.stream().mapToLong(DailyKpi::getOrderCount).sum();
        m.put("orderCount", orderCount);
        m.put("avgFulfillHours", items.stream().mapToDouble(DailyKpi::getAvgFulfillHours).average().orElse(0));
        m.put("p90FulfillHours", items.stream().mapToDouble(DailyKpi::getP90FulfillHours).average().orElse(0));
        m.put("warehouseTurnover", items.stream().mapToDouble(DailyKpi::getWarehouseTurnover).average().orElse(0));
        m.put("sortingErrorRate", orderCount == 0 ? 0 :
                items.stream().mapToDouble(k -> k.getSortingErrorRate() * k.getOrderCount()).sum() / orderCount);
        m.put("onTimeDeliveryRate", orderCount == 0 ? 0 :
                items.stream().mapToLong(k -> (long) (k.getOnTimeDeliveryRate() * k.getOrderCount())).sum() * 1.0 / orderCount);
        return m;
    }

    private Object evaluate(String expr, Map<String, Object> context) {
        try {
            ScriptEngine engine = new ScriptEngineManager().getEngineByName("nashorn");
            if (engine == null) {
                return simpleEval(expr, context);
            }
            for (Map.Entry<String, Object> e : context.entrySet()) {
                if (ALLOWED_FIELDS.contains(e.getKey())) {
                    engine.put(e.getKey(), e.getValue());
                }
            }
            Object result = engine.eval(sanitizeExpr(expr));
            if (result instanceof Number) {
                double v = ((Number) result).doubleValue();
                return Math.round(v * 100.0) / 100.0;
            }
            return result;
        } catch (Exception e) {
            log.warn("evaluate failed: {} err: {}", expr, e.getMessage());
            return simpleEval(expr, context);
        }
    }

    private Object simpleEval(String expr, Map<String, Object> context) {
        String e = sanitizeExpr(expr);
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            if (entry.getValue() instanceof Number) {
                e = e.replace(entry.getKey(), String.valueOf(((Number) entry.getValue()).doubleValue()));
            }
        }
        try {
            return Math.round(evalSimple(e) * 100.0) / 100.0;
        } catch (Exception ex) {
            return 0;
        }
    }

    private String sanitizeExpr(String expr) {
        return expr.replaceAll("[^a-zA-Z0-9+\\-*/.()\\s]", "");
    }

    private double evalSimple(String expr) {
        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < expr.length()) ? expr.charAt(pos) : -1; }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expr.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expr.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }

    private List<DailyKpi> queryKpi(FilterParams p) {
        LambdaQueryWrapper<DailyKpi> w = new LambdaQueryWrapper<>();
        if (p.getStartDate() != null) w.ge(DailyKpi::getStatDate, p.getStartDate());
        if (p.getEndDate() != null) w.le(DailyKpi::getStatDate, p.getEndDate());
        if (p.getWarehouse() != null && !p.getWarehouse().isEmpty()) w.eq(DailyKpi::getWarehouse, p.getWarehouse());
        if (p.getLine() != null && !p.getLine().isEmpty()) w.eq(DailyKpi::getLine, p.getLine());
        if (p.getCarrier() != null && !p.getCarrier().isEmpty()) w.eq(DailyKpi::getCarrier, p.getCarrier());
        return kpiMapper.selectList(w);
    }
}
