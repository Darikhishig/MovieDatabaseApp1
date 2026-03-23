package com.example.moviedatabase;

/**
 * Custom exception that wraps errors encountered while loading movie data.
 * Carries a user-friendly message suitable for display in the UI.
 */
public class MovieLoadException extends Exception {

    public MovieLoadException(String message) {
        super(message);
    }

    public MovieLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
