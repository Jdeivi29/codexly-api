package com.codexly.common.exception;

public class ForbiddenException extends BaseCoreException {
    public ForbiddenException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 403);
    }

    public ForbiddenException(String message) {
        super("", "", message, 403);
    }
}
