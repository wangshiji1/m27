# 履约全链路数据可视化平台 - 技术架构

## 1. 总体架构
```
[数据源: OMS/WMS/Sorting/TMS]
        │
        ▼
[数据接入层 Flume / DataX / Flume]
        │
        ▼
[离线数仓 Hive (ODS → DWD → DWS → ADS)]
        │ Spark 批处理
        ▼
[指标计算服务 (Spark/Flink)]   <--->  [元数据/调度: DolphinScheduler/Airflow]
        │
        ▼
[服务端 API (Spring Boot)]       <--->  [MySQL 配置库] [Redis 缓存]
        │
        ▼
[前端可视化大屏 (Vue3 + ECharts + Vite)]
```

## 2. 后端模块
- `backend` (Spring Boot / Maven)
  - `ingestion`: 数据接入（文件、Kafka、JDBC）适配层
  - `compute`: Spark 指标计算任务（ETL + 聚合）
  - `drill`: 维度钻取服务（SQL + ES）
  - `report`: 报表生成（Excel/PDF 模板）
  - `api`: REST API 控制器
  - `common`: 通用工具、配置、枚举

## 3. 数据模型（Hive）
- ODS：ods_order、ods_warehouse、ods_sorting、ods_delivery
- DWD：dwd_fulfillment_detail（宽表，含订单-仓-分拣-配送关联）
- DWS：dws_fulfillment_day/week/month（聚合指标）
- ADS：ads_kpi（对外查询）

## 4. 核心指标口径
| 指标 | 口径 | 聚合维度 |
| ---- | ---- | ---- |
| 履约时效 | 签收时间 - 下单时间（小时） | 仓库/承运商/区域/时段 |
| 仓储周转率 | 出库SKU数 / 平均库存 | 仓库/品类 |
| 分拣错误率 | 错误件数 / 总分拣件数 | 仓库/分拣机/时段 |
| 区域配送效率 | 准时送达率 | 区域/承运商/线路 |

## 5. 技术选型
- 大数据：Hadoop/HDFS、Hive、Spark SQL、Flink（可选）、Kafka
- 服务端：Spring Boot 2.7 + MyBatis-Plus + MySQL 8.0 + Redis
- 调度：Airflow / DolphinScheduler
- 前端：Vue3 + Vite + ECharts 5 + Pinia + Axios + Vue Router
- 可视化：ECharts、高德地图（区域热力）
- 报表：EasyExcel / iTextPDF

## 6. 关键接口
- `GET /api/kpi/overview?start=&end=&warehouse=&carrier=`  总览 KPI
- `GET /api/kpi/trend`  趋势（日/周/月）
- `GET /api/kpi/warehouse`  仓库维度
- `GET /api/kpi/region`  区域维度
- `GET /api/kpi/carrier`  承运商维度
- `POST /api/report/generate`  手动触发生成
- `GET /api/report/list`  报表列表
- `GET /api/report/download/{id}`  报表下载

## 7. 前端结构
- `frontend/`
  - `src/views/BigScreen.vue`  大屏主页面
  - `src/components/` KPICard、TrendChart、WarehouseBar、RegionMap、CarrierPie、LineHeatmap、FilterBar
  - `src/api/` axios 封装
  - `src/store/` filter 状态
  - `mock/` 离线 Mock 数据

## 8. 部署
- Docker Compose 本地一键启动（mysql/redis/backend/frontend）
- 生产：Kubernetes + 镜像
