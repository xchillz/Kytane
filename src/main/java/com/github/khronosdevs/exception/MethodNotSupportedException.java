package com.github.khronosdevs.exception;

public final class MethodNotSupportedException extends RuntimeException {

    public MethodNotSupportedException() {
        super("This method is not supported.");
    }
}
