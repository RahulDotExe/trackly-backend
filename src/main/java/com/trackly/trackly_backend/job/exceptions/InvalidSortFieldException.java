package com.trackly.trackly_backend.job.exceptions;

public class InvalidSortFieldException extends RuntimeException {

    public InvalidSortFieldException(String field) {
        super("Invalid sort field: " + field);
    }
}