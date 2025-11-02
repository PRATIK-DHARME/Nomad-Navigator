package com.example.nomadnavigator.domain.util;

import androidx.annotation.Nullable;

/**
 * Simple success/failure wrapper used to avoid throwing exceptions through the domain layer.
 */
public final class Result<T> {
    private final T data;
    private final Throwable error;

    private Result(@Nullable T data, @Nullable Throwable error) {
        this.data = data;
        this.error = error;
    }

    public static <T> Result<T> success(T value) {
        return new Result<>(value, null);
    }

    public static <T> Result<T> failure(Throwable throwable) {
        return new Result<>(null, throwable);
    }

    public boolean isSuccess() {
        return error == null;
    }

    public boolean isFailure() {
        return error != null;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public Throwable getError() {
        return error;
    }
}
