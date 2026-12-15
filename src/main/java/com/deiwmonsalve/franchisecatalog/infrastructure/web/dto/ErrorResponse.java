package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

/**
 * Standard error response payload returned by the API.
 *
 * @param error short HTTP error title
 * @param message detailed description of what failed
 */
public record ErrorResponse(String error, String message) {}
