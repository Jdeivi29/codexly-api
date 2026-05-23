package com.codexly.common.exception;

public class UnauthorizedException extends BaseCoreException {
    public UnauthorizedException(String serviceName, String methodName, String message) {
        super(serviceName, methodName, message, 401);
    }

}
