CREATE TABLE IF NOT EXISTS ads_daily_kpi (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_date DATE NOT NULL,
    warehouse VARCHAR(64),
    line VARCHAR(64),
    carrier VARCHAR(64),
    region VARCHAR(32),
    order_count BIGINT,
    avg_fulfill_hours DOUBLE,
    p90_fulfill_hours DOUBLE,
    warehouse_turnover DOUBLE,
    sorting_error_rate DOUBLE,
    on_time_delivery_rate DOUBLE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_stat_date (stat_date),
    KEY idx_warehouse (warehouse),
    KEY idx_carrier (carrier),
    KEY idx_region (region)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_name VARCHAR(128),
    report_type VARCHAR(32),
    period VARCHAR(32),
    file_url VARCHAR(512),
    file_type VARCHAR(16),
    status VARCHAR(16),
    params TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME,
    KEY idx_status (status),
    KEY idx_type (report_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS dwd_exception_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id VARCHAR(64),
    warehouse VARCHAR(64),
    carrier VARCHAR(64),
    region VARCHAR(32),
    exception_type VARCHAR(64) COMMENT '分拣错误/配送延误/包装破损/丢失/库存不足/其他',
    exception_level VARCHAR(16) COMMENT '一般/严重/致命',
    happen_time DATETIME,
    stat_date DATE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_stat_date (stat_date),
    KEY idx_ex_type (exception_type),
    KEY idx_warehouse (warehouse)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS custom_metric (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    metric_code VARCHAR(64) UNIQUE,
    metric_name VARCHAR(128),
    metric_expr TEXT COMMENT '指标表达式，如 orderCount / 10000',
    metric_unit VARCHAR(16),
    dimension_fields VARCHAR(256) COMMENT '分组维度，逗号分隔',
    filter_cond TEXT COMMENT '默认过滤条件 JSON',
    chart_type VARCHAR(32) DEFAULT 'line' COMMENT 'line/bar/pie/table',
    created_by VARCHAR(64),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS warehouse_dim (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) UNIQUE,
    name VARCHAR(64),
    region VARCHAR(32)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS carrier_dim (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) UNIQUE,
    name VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO warehouse_dim (code, name, region) VALUES
('BJ','北京仓','华北'),('SH','上海仓','华东'),('GZ','广州仓','华南'),
('CD','成都仓','西南'),('WH','武汉仓','华中');

INSERT IGNORE INTO carrier_dim (code, name) VALUES
('SF','顺丰'),('JD','京东'),('ZTO','中通'),('YTO','圆通'),('YD','韵达');
