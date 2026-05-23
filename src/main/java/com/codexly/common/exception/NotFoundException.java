package com.codexly.common.exception;

public class NotFoundException extends BaseCoreException {
    public NotFoundException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 404);
    }

    public NotFoundException(String message) {
        super("", "", message, 404);
    }
}
