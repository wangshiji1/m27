package com.logistics.fulfillment.ingestion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据接入服务：支持从本地目录/HDFS/Kafka/JDBC多源接入
 * 本实现以本地文件系统为示例，可通过扩展 SourceAdapter 支持多源
 */
@Slf4j
@Service
public class IngestionService {

    @Value("${app.ingestion.base-dir:./data/ingestion}")
    private String baseDir;

    private final List<SourceAdapter> adapters = new ArrayList<>();

    public IngestionService() {
        adapters.add(new FileSourceAdapter());
    }

    public void registerAdapter(SourceAdapter adapter) {
        adapters.add(adapter);
    }

    public List<String> listSources() {
        List<String> files = new ArrayList<>();
        Path root = Paths.get(baseDir);
        if (!Files.exists(root)) {
            try {
                Files.createDirectories(root);
            } catch (IOException e) {
                log.warn("create base dir failed: {}", e.getMessage());
            }
        }
        try {
            Files.walk(root)
                    .filter(Files::isRegularFile)
                    .map(p -> p.toAbsolutePath().toString())
                    .forEach(files::add);
        } catch (IOException e) {
            log.warn("list sources failed: {}", e.getMessage());
        }
        return files;
    }

    public void ingestAll() {
        for (SourceAdapter adapter : adapters) {
            try {
                adapter.load(baseDir);
            } catch (Exception e) {
                log.error("adapter {} failed", adapter.name(), e);
            }
        }
    }
}
