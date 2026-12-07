package com.paisatrack.storage;

import com.paisatrack.exception.StorageException;
import com.paisatrack.model.AppSettings;
import com.paisatrack.util.CsvUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * CSV persistence for AppSettings.
 */
public class SettingsRepository {

    private static final String HEADER = "userName,currencySymbol,monthlySavingsGoal";
    private final Path filePath;

    public SettingsRepository(Path filePath) {
        this.filePath = filePath;
    }

    public AppSettings load() {
        if (!Files.exists(filePath)) {
            AppSettings defaults = new AppSettings();
            save(defaults);
            return defaults;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip header
            String row = reader.readLine();
            if (row == null || row.isBlank()) {
                return new AppSettings();
            }
            List<String> fields = CsvUtils.parseRow(row);
            String userName = fields.size() > 0 ? fields.get(0) : "Student User";
            String symbol = fields.size() > 1 ? fields.get(1) : "₹";
            double goal = fields.size() > 2 ? Double.parseDouble(fields.get(2).trim()) : 5000.0;
            return new AppSettings(userName, symbol, goal);
        } catch (Exception e) {
            return new AppSettings();
        }
    }

    public void save(AppSettings settings) {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                writer.write(CsvUtils.joinRow(
                        settings.getUserName(),
                        settings.getCurrencySymbol(),
                        String.format(Locale.US, "%.2f", settings.getMonthlySavingsGoal())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new StorageException("Failed to save settings to: " + filePath, e);
        }
    }
}
