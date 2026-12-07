package com.paisatrack.storage;

import com.paisatrack.exception.StorageException;
import com.paisatrack.model.CsvSerializable;
import com.paisatrack.util.CsvUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract template for CSV file persistence with automatic file creation
 * and safe row parsing.
 */
public abstract class AbstractCsvRepository<T extends CsvSerializable> implements CsvRepository<T> {

    private final Path filePath;
    private final String headerRow;

    protected AbstractCsvRepository(Path filePath, String headerRow) {
        this.filePath = filePath;
        this.headerRow = headerRow;
        ensureFileExists();
    }

    @Override
    public Path getFilePath() {
        return filePath;
    }

    protected void ensureFileExists() {
        try {
            Path parent = filePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                    writer.write(headerRow);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new StorageException("Failed to initialize CSV file: " + filePath, e);
        }
    }

    @Override
    public List<T> loadAll() {
        ensureFileExists();
        List<T> results = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                if (line.isBlank()) {
                    continue;
                }
                try {
                    List<String> fields = CsvUtils.parseRow(line);
                    T item = fromCsvFields(fields);
                    if (item != null) {
                        results.add(item);
                    }
                } catch (Exception ignored) {
                    // Skip malformed row safely rather than crashing the entire load
                }
            }
        } catch (IOException e) {
            throw new StorageException("Failed to read CSV file: " + filePath, e);
        }
        return results;
    }

    @Override
    public void saveAll(List<T> items) {
        ensureFileExists();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(headerRow);
            writer.newLine();
            if (items != null) {
                for (T item : items) {
                    writer.write(item.toCsvRow());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write CSV file: " + filePath, e);
        }
    }

    protected abstract T fromCsvFields(List<String> fields);
}
