package com.codexly.common.exception;

public class InternalErrorException extends BaseCoreException {
    public InternalErrorException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 500);
    }

    public InternalErrorException(String message) {
        super("", "", message, 500);
    }
}
