package com.logistics.fulfillment.ingestion;

import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
public class FileSourceAdapter implements SourceAdapter {

    @Override
    public String name() {
        return "file";
    }

    @Override
    public void load(String baseDir) throws Exception {
        Path dir = Paths.get(baseDir);
        if (!Files.exists(dir)) {
            return;
        }
        long count = Files.walk(dir).filter(Files::isRegularFile).count();
        log.info("file ingestion scanned {} files under {}", count, baseDir);
    }
}
