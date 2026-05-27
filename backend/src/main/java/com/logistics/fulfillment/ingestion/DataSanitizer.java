package com.logistics.fulfillment.ingestion;

import com.logistics.fulfillment.entity.DailyKpi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据清洗过滤器：
 * - 校验分拣数据时间戳合法性（超出时间窗口的数据剔除）
 * - 过滤当日数据中混入的历史数据
 * - 防止数据穿越：stat_date 必须落在允许的时间范围内
 */
@Slf4j
@Component
public class DataSanitizer {

    /**
     * 允许的数据窗口范围：向前 N 天 / 向后 M 天
     * 超出此范围的分拣数据视为异常数据，予以剔除
     */
    private static final int BACKWARD_DAYS = 30;
    private static final int FORWARD_DAYS = 1;

    public List<DailyKpi> filterInvalidTimestamp(List<DailyKpi> records) {
        LocalDate today = LocalDate.now();
        LocalDate lowerBound = today.minusDays(BACKWARD_DAYS);
        LocalDate upperBound = today.plusDays(FORWARD_DAYS);

        List<DailyKpi> valid = new ArrayList<>();
        int rejected = 0;
        for (DailyKpi r : records) {
            LocalDate statDate = r.getStatDate();
            if (statDate == null) {
                rejected++;
                log.warn("reject record: statDate is null");
                continue;
            }
            if (statDate.isBefore(lowerBound) || statDate.isAfter(upperBound)) {
                rejected++;
                log.warn("reject record: statDate {} out of window [{}, {}]",
                        statDate, lowerBound, upperBound);
                continue;
            }
            valid.add(r);
        }
        if (rejected > 0) {
            log.info("sanitize: {} rejected, {} accepted out of {} records",
                    rejected, valid.size(), records.size());
        }
        return valid;
    }

    /**
     * 校验单条记录的时间戳是否合法
     */
    public boolean isValidTimestamp(LocalDate statDate) {
        if (statDate == null) return false;
        LocalDate today = LocalDate.now();
        return !statDate.isBefore(today.minusDays(BACKWARD_DAYS))
                && !statDate.isAfter(today.plusDays(FORWARD_DAYS));
    }
}
