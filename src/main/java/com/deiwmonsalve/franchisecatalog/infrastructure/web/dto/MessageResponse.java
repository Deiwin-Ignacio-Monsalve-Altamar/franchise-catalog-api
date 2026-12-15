package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

/**
 * Standard confirmation message payload returned by the API.
 *
 * @param message confirmation description of the completed operation
 */
public record MessageResponse(String message) {
    public static MessageResponse of(String message) {
        return new MessageResponse(message);
    }
}
