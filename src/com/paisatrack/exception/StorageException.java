package com.paisatrack.exception;

/**
 * Thrown when reading from or writing to CSV storage fails.
 */
public class StorageException extends PaisaTrackException {
    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
