package com.paisatrack.storage;

import java.nio.file.Path;
import java.util.List;

/**
 * Generic persistence contract for CSV-backed repositories.
 */
public interface CsvRepository<T> {
    List<T> loadAll();
    void saveAll(List<T> items);
    Path getFilePath();
}
