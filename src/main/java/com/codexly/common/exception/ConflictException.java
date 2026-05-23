package com.codexly.common.exception;

public class ConflictException extends BaseCoreException {
    public ConflictException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 409);
    }

    public ConflictException(String message) {
        super("", "", message, 409);
    }
}
