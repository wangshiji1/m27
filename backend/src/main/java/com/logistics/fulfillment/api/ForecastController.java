package com.logistics.fulfillment.api;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.R;
import com.logistics.fulfillment.forecast.ForecastService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/forecast")
@RequiredArgsConstructor
public class ForecastController {

    private final ForecastService forecastService;

    @GetMapping("/orders")
    public R<Map<String, Object>> forecastOrders(
            FilterParams p,
            @RequestParam(defaultValue = "7") int days) {
        return R.ok(forecastService.forecastOrders(p, Math.max(1, Math.min(30, days))));
    }
}
