package com.logistics.fulfillment.ingestion;

public interface SourceAdapter {
    String name();

    void load(String baseDir) throws Exception;
}
