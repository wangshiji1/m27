# 履约全链路数据可视化平台

后端基于大数据组件清洗履约订单、仓储、分拣、配送全链路数据；前端搭建多维可视化大屏，支持异常归因分析、单量预测、自定义指标配置。

## 项目结构

```
.
├── backend/          # Spring Boot 后端
│   ├── src/main/java/com/logistics/fulfillment
│   │   ├── api/          # REST API 控制器
│   │   ├── analysis/     # 异常归因分析
│   │   ├── compute/      # 指标计算
│   │   ├── custom/       # 自定义指标引擎
│   │   ├── drill/        # 维度钻取
│   │   ├── forecast/     # 预测服务
│   │   ├── ingestion/    # 数据接入
│   │   ├── report/       # 报表生成
│   │   └── schedule/     # 定时任务
│   └── pom.xml
├── frontend/         # Vue3 + ECharts 前端
│   └── src/
│       ├── views/        # 大屏 & 自定义指标页面
│       ├── components/   # 图表组件
│       └── api/          # API 封装
├── docker-compose.yml
└── README.md
```

## 核心能力

### 1. 数据接入层
- 支持多源接入：HDFS / OSS / Kafka / JDBC / 本地文件
- 数据清洗：时间戳校验（30天内）、脏数据剔除

### 2. 指标计算层
- 核心指标：履约时效、仓储周转率、分拣错误率、准时送达率
- 计算引擎：Spark SQL（生产）/ 内存计算（开发）
- 调度：每日自动任务 + 手动触发

### 3. 维度钻取层
- 维度：仓库 / 线路 / 承运商 / 区域 / 时间段
- 粒度：日 / 周 / 月
- 聚合：自动加权平均，边界值防护（负数 / 除零）

### 4. 报表生成层
- 日 / 周 / 月自动报表（Excel）
- 多维度分析输出
- 下载与归档

### 5. 异常归因分析（新增）
- 异常类型占比统计：分拣错误 / 配送延误 / 包装破损 / 丢失 / 库存不足
- 异常级别分布：一般 / 严重 / 致命
- 按仓库 / 承运商 / 区域维度钻取

### 6. 单量预测（新增）
- 算法：加权移动平均 + 周度季节性因子
- 预测未来 N 天（1~30 天）
- 输出置信区间 [lower, upper]

### 7. 自定义指标配置（新增）
- 指标表达式：如 `orderCount / avgFulfillHours`
- 自定义分组维度、图表类型
- 表达式求值引擎：Nashorn JS / 简化解析器

## 快速开始

### 方式一：Docker Compose（推荐）

```bash
docker-compose up -d
```
- 大屏：http://localhost:5173
- 自定义指标：http://localhost:5173/#/metric
- 后端 API：http://localhost:8080/api

### 方式二：本地开发

**后端**
```bash
cd backend
mvn spring-boot:run
```
- 需要 MySQL 8.0 + Redis
- 执行 `src/main/resources/schema.sql` 初始化库表

**前端**
```bash
cd frontend
npm install
npm run dev
```

## API 概览

| 模块 | 接口 | 说明 |
|------|------|------|
| KPI | `GET /kpi/overview` | 总览指标 |
| | `GET /kpi/trend` | 趋势 |
| | `GET /kpi/warehouse` | 仓库维度 |
| 异常 | `GET /exception/overview` | 异常归因总览 |
| | `GET /exception/trend` | 异常趋势 |
| 预测 | `GET /forecast/orders?days=7` | 单量预测 |
| 自定义指标 | `GET /metric` | 列表 |
| | `POST /metric` | 创建 |
| | `GET /metric/{id}/compute` | 计算 |
| 运维 | `POST /ops/compute` | 手动计算指标 |
| | `POST /ops/generate-exception` | 生成异常测试数据 |

## 架构升级说明

### v1 → v2 新增能力
1. **异常工单归因分析**：`analysis/ExceptionAnalysisService.java`
2. **单量预测**：`forecast/ForecastService.java`（WMA + 周季节因子）
3. **自定义指标引擎**：`custom/CustomMetricService.java`（表达式求值）
4. **前端大屏升级**：3行2列布局，新增异常归因、预测图表
5. **自定义指标配置页**：`/views/CustomMetric.vue`

### 算法说明

**加权移动平均 (WMA)**
```
预测值 = Σ(历史值[i] * 权重[i]) / Σ权重[i]
权重随时间线性递增
```

**周度季节性因子**
```
周几因子 = 周几平均单量 / 整体平均单量
预测值 *= 周几因子
```

**置信区间**
```
置信半宽 = 历史标准差 * (0.3 + 0.05 * 预测天数)
```

## 生产对接

离线数仓对接参考：
```sql
-- ODS 层原始表
CREATE TABLE ods_order (...) PARTITIONED BY (dt STRING);
CREATE TABLE ods_warehouse (...) PARTITIONED BY (dt STRING);

-- DWD 宽表
CREATE TABLE dwd_fulfillment_detail AS
SELECT ... FROM ods_order o
LEFT JOIN ods_warehouse w ON o.order_id = w.order_id
LEFT JOIN ods_sorting s ON o.order_id = s.order_id
LEFT JOIN ods_delivery d ON o.order_id = d.order_id;

-- DWS 日聚合
CREATE TABLE dws_fulfillment_day AS
SELECT dt, warehouse, carrier, region,
  COUNT(1) AS order_count,
  AVG(d.sign_time - o.create_time) AS avg_fulfill_hours
FROM dwd_fulfillment_detail
GROUP BY dt, warehouse, carrier, region;
```
