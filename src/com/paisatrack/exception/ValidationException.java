package com.paisatrack.exception;

/**
 * Thrown when user input or domain invariants fail validation.
 */
public class ValidationException extends PaisaTrackException {
    public ValidationException(String message) {
        super(message);
    }
}
