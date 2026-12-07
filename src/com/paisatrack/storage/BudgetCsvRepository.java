package com.paisatrack.storage;

import com.paisatrack.model.Budget;
import com.paisatrack.util.DateUtils;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

/**
 * CSV repository for monthly Budget records.
 */
public class BudgetCsvRepository extends AbstractCsvRepository<Budget> {

    public static final String HEADER = "id,categoryName,yearMonth,limitAmount";

    public BudgetCsvRepository(Path filePath) {
        super(filePath, HEADER);
    }

    @Override
    protected Budget fromCsvFields(List<String> fields) {
        if (fields.size() < 4) {
            return null;
        }
        String id = fields.get(0);
        String categoryName = fields.get(1);
        YearMonth ym = DateUtils.parseYearMonth(fields.get(2));
        double limit = Double.parseDouble(fields.get(3).trim());
        return new Budget(id, categoryName, ym, limit);
    }
}
