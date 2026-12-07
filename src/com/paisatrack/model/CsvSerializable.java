package com.paisatrack.model;

/**
 * Contract for domain entities that can be serialized to a CSV row.
 */
public interface CsvSerializable {
    String toCsvRow();
}
