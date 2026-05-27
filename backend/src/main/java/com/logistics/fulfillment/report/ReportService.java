package com.logistics.fulfillment.report;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.drill.DrillService;
import com.logistics.fulfillment.entity.Report;
import com.logistics.fulfillment.mapper.ReportMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 报表生成服务：支持 Excel、PDF（PDF 预留扩展）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final DrillService drillService;

    @Value("${app.report.output-dir:./data/reports}")
    private String outputDir;

    public Report generate(String reportType, String period, FilterParams params) {
        Report report = new Report();
        report.setReportName(reportType + "_" + period);
        report.setReportType(reportType);
        report.setPeriod(period);
        report.setStatus("RUNNING");
        report.setFileType("xlsx");
        report.setParams(toJson(params));
        report.setCreatedAt(LocalDateTime.now());
        reportMapper.insert(report);

        try {
            Files.createDirectories(Paths.get(outputDir));
            String fileName = "fulfillment_" + reportType.toLowerCase() + "_" + period + "_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";
            Path path = Paths.get(outputDir, fileName);

            List<ReportRow> rows = buildRows(params);
            EasyExcel.write(new File(path.toUri()), ReportRow.class)
                    .sheet("履约分析")
                    .doWrite(rows);

            report.setStatus("SUCCESS");
            report.setFileUrl(path.toAbsolutePath().toString());
            report.setFinishedAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("generate report failed", e);
            report.setStatus("FAILED");
        }
        reportMapper.updateById(report);
        return report;
    }

    private List<ReportRow> buildRows(FilterParams params) {
        List<Map<String, Object>> warehouseList = drillService.warehouse(params);
        List<Map<String, Object>> carrierList = drillService.carrier(params);
        List<Map<String, Object>> regionList = drillService.region(params);
        List<ReportRow> rows = new ArrayList<>();

        rows.add(titleRow("=== 仓库维度 ==="));
        for (Map<String, Object> m : warehouseList) {
            ReportRow r = new ReportRow();
            r.setDimension("仓库");
            r.setName(String.valueOf(m.get("warehouse")));
            r.setOrderCount(((Number) m.get("orderCount")).longValue());
            r.setAvgFulfillHours(((Number) m.get("avgFulfillHours")).doubleValue());
            r.setSortingErrorRate(((Number) m.get("sortingErrorRate")).doubleValue());
            r.setOnTimeDeliveryRate(((Number) m.get("onTimeDeliveryRate")).doubleValue());
            r.setWarehouseTurnover(((Number) m.get("warehouseTurnover")).doubleValue());
            rows.add(r);
        }
        rows.add(titleRow("=== 承运商维度 ==="));
        for (Map<String, Object> m : carrierList) {
            ReportRow r = new ReportRow();
            r.setDimension("承运商");
            r.setName(String.valueOf(m.get("carrier")));
            r.setOrderCount(((Number) m.get("orderCount")).longValue());
            r.setAvgFulfillHours(((Number) m.get("avgFulfillHours")).doubleValue());
            r.setSortingErrorRate(((Number) m.get("sortingErrorRate")).doubleValue());
            r.setOnTimeDeliveryRate(((Number) m.get("onTimeDeliveryRate")).doubleValue());
            rows.add(r);
        }
        rows.add(titleRow("=== 区域维度 ==="));
        for (Map<String, Object> m : regionList) {
            ReportRow r = new ReportRow();
            r.setDimension("区域");
            r.setName(String.valueOf(m.get("region")));
            r.setOrderCount(((Number) m.get("orderCount")).longValue());
            r.setAvgFulfillHours(((Number) m.get("avgFulfillHours")).doubleValue());
            r.setOnTimeDeliveryRate(((Number) m.get("onTimeDeliveryRate")).doubleValue());
            rows.add(r);
        }
        return rows;
    }

    private ReportRow titleRow(String title) {
        ReportRow r = new ReportRow();
        r.setDimension(title);
        return r;
    }

    private String toJson(FilterParams p) {
        if (p == null) return "{}";
        return "{\"startDate\":\"" + p.getStartDate() + "\",\"endDate\":\"" + p.getEndDate()
                + "\",\"warehouse\":\"" + str(p.getWarehouse()) + "\",\"line\":\"" + str(p.getLine())
                + "\",\"carrier\":\"" + str(p.getCarrier()) + "\",\"granularity\":\"" + p.getGranularity() + "\"}";
    }

    private String str(String s) { return s == null ? "" : s; }

    public List<Report> list() {
        return reportMapper.selectList(null);
    }

    public Report get(Long id) {
        return reportMapper.selectById(id);
    }

    @Data
    public static class ReportRow {
        @ExcelProperty("维度")
        private String dimension;
        @ExcelProperty("名称")
        private String name;
        @ExcelProperty("订单量")
        private Long orderCount;
        @ExcelProperty("平均履约时效(小时)")
        private Double avgFulfillHours;
        @ExcelProperty("分拣错误率(%)")
        private Double sortingErrorRate;
        @ExcelProperty("准时送达率(%)")
        private Double onTimeDeliveryRate;
        @ExcelProperty("仓储周转率")
        private Double warehouseTurnover;
    }
}
