package com.codexly.common.exception;

public class BadRequestException extends BaseCoreException {
    public BadRequestException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 400);
    }

    public BadRequestException(String message) {
        super("", "", message, 400);
    }
}
