package com.logistics.fulfillment.api;

import com.logistics.fulfillment.common.FilterParams;
import com.logistics.fulfillment.common.R;
import com.logistics.fulfillment.custom.CustomMetricService;
import com.logistics.fulfillment.entity.CustomMetric;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/metric")
@RequiredArgsConstructor
public class CustomMetricController {

    private final CustomMetricService metricService;

    @GetMapping
    public R<List<CustomMetric>> list() {
        return R.ok(metricService.list());
    }

    @GetMapping("/{id}")
    public R<CustomMetric> get(@PathVariable Long id) {
        return R.ok(metricService.get(id));
    }

    @PostMapping
    public R<CustomMetric> create(@RequestBody CustomMetric metric) {
        return R.ok(metricService.create(metric));
    }

    @PutMapping
    public R<CustomMetric> update(@RequestBody CustomMetric metric) {
        return R.ok(metricService.update(metric));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        metricService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}/compute")
    public R<Map<String, Object>> compute(
            @PathVariable Long id,
            FilterParams params) {
        return R.ok(metricService.compute(id, params));
    }
}
