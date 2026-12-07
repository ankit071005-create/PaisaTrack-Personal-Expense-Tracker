package com.paisatrack.storage;

import com.paisatrack.model.Category;
import com.paisatrack.model.TransactionType;

import java.nio.file.Path;
import java.util.List;

/**
 * CSV repository for Category records.
 */
public class CategoryCsvRepository extends AbstractCsvRepository<Category> {

    public static final String HEADER = "id,name,type,colorHex,defaultCategory";

    public CategoryCsvRepository(Path filePath) {
        super(filePath, HEADER);
    }

    @Override
    protected Category fromCsvFields(List<String> fields) {
        if (fields.size() < 4) {
            return null;
        }
        String id = fields.get(0);
        String name = fields.get(1);
        TransactionType type = TransactionType.valueOf(fields.get(2).trim().toUpperCase());
        String colorHex = fields.get(3);
        boolean isDefault = fields.size() > 4 && Boolean.parseBoolean(fields.get(4).trim());
        return new Category(id, name, type, colorHex, isDefault);
    }
}
