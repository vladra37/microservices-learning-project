package com.epam.microservices.resource.exception;

/** Thrown when the comma-separated ID list is too long or contains a non-positive-integer value. */
public class InvalidIdCsvException extends RuntimeException {

    private InvalidIdCsvException(String message) {
        super(message);
    }

    public static InvalidIdCsvException tooLong(int length, int maxLength) {
        return new InvalidIdCsvException(
                "CSV string is too long: received " + length + " characters, maximum allowed is " + maxLength);
    }

    public static InvalidIdCsvException invalidValue(String value) {
        return new InvalidIdCsvException("Invalid ID format: '" + value + "'. Only positive integers are allowed");
    }
}
