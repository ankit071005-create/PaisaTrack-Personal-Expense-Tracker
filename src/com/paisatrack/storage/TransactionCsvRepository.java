package com.paisatrack.storage;

import com.paisatrack.exception.StorageException;
import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.util.DateUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * CSV repository for Transaction records.
 */
public class TransactionCsvRepository extends AbstractCsvRepository<Transaction> {

    public static final String HEADER = "id,description,amount,type,category,date,paymentMethod,notes";

    public TransactionCsvRepository(Path filePath) {
        super(filePath, HEADER);
    }

    @Override
    protected Transaction fromCsvFields(List<String> fields) {
        if (fields.size() < 7) {
            return null;
        }
        String id = fields.get(0);
        String description = fields.get(1);
        double amount = Double.parseDouble(fields.get(2).trim());
        TransactionType type = TransactionType.valueOf(fields.get(3).trim().toUpperCase());
        String category = fields.get(4);
        LocalDate date = DateUtils.parseDate(fields.get(5));
        PaymentMethod method = PaymentMethod.fromString(fields.get(6));
        String notes = fields.size() > 7 ? fields.get(7) : "";
        return Transaction.create(id, type, description, amount, category, date, method, notes);
    }

    public void exportToCsv(Path exportPath, List<Transaction> transactions) {
        try {
            if (exportPath.getParent() != null) {
                Files.createDirectories(exportPath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(exportPath, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Transaction tx : transactions) {
                    writer.write(tx.toCsvRow());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new StorageException("Failed to export transactions to: " + exportPath, e);
        }
    }
}
