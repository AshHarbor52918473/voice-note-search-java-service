package com.example.voicesearch.client;

import com.example.voicesearch.model.InfraiError;

public final class InfraiException extends RuntimeException {
    private final InfraiError error;
    private final int statusCode;

    public InfraiException(InfraiError error, int statusCode) {
        super(error.code() + ": " + error.message());
        this.error = error;
        this.statusCode = statusCode;
    }

    public InfraiError error() {
        return error;
    }

    public int statusCode() {
        return statusCode;
    }
}
