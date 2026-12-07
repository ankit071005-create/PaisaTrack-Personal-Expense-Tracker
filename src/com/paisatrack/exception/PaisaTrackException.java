package com.paisatrack.exception;

/**
 * Base exception for all application-specific errors in PaisaTrack.
 */
public class PaisaTrackException extends RuntimeException {
    public PaisaTrackException(String message) {
        super(message);
    }

    public PaisaTrackException(String message, Throwable cause) {
        super(message, cause);
    }
}
