package com.logistics.fulfillment.api;

import com.logistics.fulfillment.analysis.ExceptionAnalysisService;
import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exception")
@RequiredArgsConstructor
public class ExceptionController {

    private final ExceptionAnalysisService service;

    @GetMapping("/overview")
    public R<Map<String, Object>> overview(FilterParams p) {
        return R.ok(service.overview(p));
    }

    @GetMapping("/trend")
    public R<List<Map<String, Object>>> trend(FilterParams p) {
        return R.ok(service.trend(p));
    }

    @GetMapping("/warehouse")
    public R<List<Map<String, Object>>> byWarehouse(FilterParams p) {
        return R.ok(service.byWarehouse(p));
    }

    @GetMapping("/carrier")
    public R<List<Map<String, Object>>> byCarrier(FilterParams p) {
        return R.ok(service.byCarrier(p));
    }

    @GetMapping("/region")
    public R<List<Map<String, Object>>> byRegion(FilterParams p) {
        return R.ok(service.byRegion(p));
    }
}
