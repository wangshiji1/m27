package com.logistics.fulfillment.api;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.R;
import com.logistics.fulfillment.compute.ComputeService;
import com.logistics.fulfillment.compute.MockDataGenerator;
import com.logistics.fulfillment.ingestion.IngestionService;
import com.logistics.fulfillment.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/ops")
@RequiredArgsConstructor
public class OpsController {

    private final IngestionService ingestionService;
    private final ComputeService computeService;
    private final ReportService reportService;
    private final MockDataGenerator mockDataGenerator;

    @PostMapping("/ingest")
    public R<String> ingest() {
        ingestionService.ingestAll();
        return R.ok("ingested");
    }

    @PostMapping("/compute")
    public R<Integer> compute(@RequestParam(required = false) String date) {
        LocalDate d = date == null ? LocalDate.now().minusDays(1) : LocalDate.parse(date);
        return R.ok(computeService.runDaily(d));
    }

    @PostMapping("/generate-exception")
    public R<Integer> generateException(@RequestParam(required = false) String date) {
        LocalDate d = date == null ? LocalDate.now().minusDays(1) : LocalDate.parse(date);
        return R.ok(mockDataGenerator.generateExceptionOrders(d));
    }

    @PostMapping("/report/generate")
    public R<Object> generateReport(@RequestBody Map<String, Object> body) {
        String type = (String) body.getOrDefault("reportType", "DAILY");
        String period = (String) body.getOrDefault("period", LocalDate.now().minusDays(1).toString());
        FilterParams p = new FilterParams();
        if (body.containsKey("startDate")) p.setStartDate(LocalDate.parse((String) body.get("startDate")));
        if (body.containsKey("endDate")) p.setEndDate(LocalDate.parse((String) body.get("endDate")));
        if (body.containsKey("warehouse")) p.setWarehouse((String) body.get("warehouse"));
        if (body.containsKey("line")) p.setLine((String) body.get("line"));
        if (body.containsKey("carrier")) p.setCarrier((String) body.get("carrier"));
        return R.ok(reportService.generate(type, period, p));
    }

    @GetMapping("/report/list")
    public R<Object> listReports() {
        return R.ok(reportService.list());
    }

    @GetMapping("/report/download/{id}")
    public R<Object> download(@PathVariable Long id) {
        return R.ok(reportService.get(id));
    }
}
