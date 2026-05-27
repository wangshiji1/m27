package com.logistics.fulfillment.common;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FilterParams {
    private LocalDate startDate;
    private LocalDate endDate;
    private String warehouse;
    private String line;
    private String carrier;
    private String region;
    private Granularity granularity = Granularity.DAY;
}
