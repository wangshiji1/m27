package com.logistics.fulfillment.api;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.R;
import com.logistics.fulfillment.drill.DrillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/kpi")
@RequiredArgsConstructor
public class KpiController {

    private final DrillService drillService;

    @GetMapping("/overview")
    public R<Map<String, Object>> overview(FilterParams params) {
        return R.ok(drillService.overview(params));
    }

    @GetMapping("/trend")
    public R<List<Map<String, Object>>> trend(FilterParams params) {
        return R.ok(drillService.trend(params));
    }

    @GetMapping("/warehouse")
    public R<List<Map<String, Object>>> warehouse(FilterParams params) {
        return R.ok(drillService.warehouse(params));
    }

    @GetMapping("/region")
    public R<List<Map<String, Object>>> region(FilterParams params) {
        return R.ok(drillService.region(params));
    }

    @GetMapping("/carrier")
    public R<List<Map<String, Object>>> carrier(FilterParams params) {
        return R.ok(drillService.carrier(params));
    }

    @GetMapping("/line")
    public R<List<Map<String, Object>>> line(FilterParams params) {
        return R.ok(drillService.line(params));
    }
}
