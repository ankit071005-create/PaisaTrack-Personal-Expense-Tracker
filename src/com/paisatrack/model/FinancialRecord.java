package com.paisatrack.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Abstract base class for all persistent domain entities in PaisaTrack.
 * Demonstrates abstraction, encapsulation, and interface implementation.
 */
public abstract class FinancialRecord implements Identifiable, CsvSerializable {

    private final String id;

    protected FinancialRecord() {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    protected FinancialRecord(String id) {
        if (id == null || id.isBlank()) {
            this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } else {
            this.id = id.trim();
        }
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FinancialRecord that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
