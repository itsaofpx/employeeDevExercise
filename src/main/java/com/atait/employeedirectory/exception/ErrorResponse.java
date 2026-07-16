package com.atait.employeedirectory.exception;

/**
 * Consistent JSON error body returned for every failed request, e.g.
 * {"message": "Employee not found"}
 */
public record ErrorResponse(String message) {
}
