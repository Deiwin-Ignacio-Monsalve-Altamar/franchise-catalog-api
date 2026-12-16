package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

public record ApiResponse<T>(T result) {

    public static <T> ApiResponse<T> of(T result) {
        return new ApiResponse<>(result);
    }
}
