package com.logistics.fulfillment.forecast;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.entity.DailyKpi;
import com.logistics.fulfillment.mapper.DailyKpiMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 履约单量预测服务
 * 算法：加权移动平均 (Weighted Moving Average) + 周度季节性因子
 * - 输入：历史 N 天的日单量
 * - 输出：未来 M 天的预测单量，含置信区间
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ForecastService {

    private final DailyKpiMapper kpiMapper;

    /**
     * 预测未来 N 天的履约单量
     * @param days 预测天数，默认 7 天
     */
    public Map<String, Object> forecastOrders(FilterParams p, int days) {
        List<DailyKpi> list = query(p);
        if (list.isEmpty()) {
            return emptyResult(days);
        }

        Map<LocalDate, Long> dailyOrders = list.stream()
                .collect(Collectors.groupingBy(DailyKpi::getStatDate,
                        Collectors.summingLong(DailyKpi::getOrderCount)));

        List<LocalDate> sortedDates = dailyOrders.keySet().stream().sorted().collect(Collectors.toList());
        if (sortedDates.size() < 3) {
            return emptyResult(days);
        }

        List<Double> historical = sortedDates.stream()
                .map(d -> dailyOrders.get(d).doubleValue())
                .collect(Collectors.toList());

        double[] weeklyFactors = computeWeeklySeasonalFactors(dailyOrders, sortedDates);
        double[] forecast = weightedMovingAverageForecast(historical, weeklyFactors, days);
        double[] confidence = computeConfidenceInterval(historical, forecast.length);

        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate lastDate = sortedDates.get(sortedDates.size() - 1);
        for (int i = 0; i < days; i++) {
            LocalDate d = lastDate.plusDays(i + 1);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", d.toString());
            row.put("forecast", Math.round(forecast[i]));
            row.put("lowerBound", Math.max(0, Math.round(forecast[i] - confidence[i])));
            row.put("upperBound", Math.round(forecast[i] + confidence[i]));
            result.add(row);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("historicalCount", sortedDates.size());
        res.put("forecastDays", days);
        res.put("forecast", result);
        return res;
    }

    /**
     * 加权移动平均预测：近期数据权重更高
     */
    private double[] weightedMovingAverageForecast(List<Double> historical, double[] weeklyFactors, int days) {
        int window = Math.min(14, historical.size());
        double[] weights = new double[window];
        double sumWeight = 0;
        for (int i = 0; i < window; i++) {
            weights[i] = (i + 1) * 1.0 / (window * (window + 1) / 2);
            sumWeight += weights[i];
        }

        double[] forecast = new double[days];
        List<Double> extended = new ArrayList<>(historical);

        for (int i = 0; i < days; i++) {
            double pred = 0;
            for (int j = 0; j < window; j++) {
                pred += extended.get(extended.size() - window + j) * weights[j];
            }
            pred /= sumWeight;
            int dayOfWeekIdx = (LocalDate.now().plusDays(i + 1).getDayOfWeek().getValue() - 1) % 7;
            pred *= weeklyFactors[dayOfWeekIdx];
            pred *= (1 + 0.005 * i);
            forecast[i] = pred;
            extended.add(pred);
        }
        return forecast;
    }

    /**
     * 计算周度季节性因子（周几的单量相对平均水平的倍数）
     */
    private double[] computeWeeklySeasonalFactors(Map<LocalDate, Long> dailyOrders, List<LocalDate> sortedDates) {
        double[] daySum = new double[7];
        int[] dayCount = new int[7];
        double totalAvg = 0;
        int total = 0;
        for (LocalDate d : sortedDates) {
            long orders = dailyOrders.get(d);
            int idx = d.getDayOfWeek().getValue() - 1;
            daySum[idx] += orders;
            dayCount[idx]++;
            totalAvg += orders;
            total++;
        }
        double avg = total == 0 ? 1 : totalAvg / total;
        double[] factors = new double[7];
        for (int i = 0; i < 7; i++) {
            factors[i] = dayCount[i] == 0 ? 1.0 : (daySum[i] / dayCount[i]) / avg;
            if (factors[i] < 0.5) factors[i] = 0.5;
            if (factors[i] > 1.5) factors[i] = 1.5;
        }
        return factors;
    }

    private double[] computeConfidenceInterval(List<Double> historical, int n) {
        double mean = historical.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = historical.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0);
        double std = Math.sqrt(variance);
        double[] ci = new double[n];
        for (int i = 0; i < n; i++) {
            ci[i] = std * (0.3 + 0.05 * i);
        }
        return ci;
    }

    private List<DailyKpi> query(FilterParams p) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DailyKpi> w =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (p.getStartDate() != null) w.ge(DailyKpi::getStatDate, p.getStartDate());
        if (p.getEndDate() != null) w.le(DailyKpi::getStatDate, p.getEndDate());
        if (p.getWarehouse() != null && !p.getWarehouse().isEmpty()) w.eq(DailyKpi::getWarehouse, p.getWarehouse());
        if (p.getLine() != null && !p.getLine().isEmpty()) w.eq(DailyKpi::getLine, p.getLine());
        if (p.getCarrier() != null && !p.getCarrier().isEmpty()) w.eq(DailyKpi::getCarrier, p.getCarrier());
        return kpiMapper.selectList(w);
    }

    private Map<String, Object> emptyResult(int days) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("historicalCount", 0);
        m.put("forecastDays", days);
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", LocalDate.now().plusDays(i + 1).toString());
            row.put("forecast", 0);
            row.put("lowerBound", 0);
            row.put("upperBound", 0);
            list.add(row);
        }
        m.put("forecast", list);
        return m;
    }
}
