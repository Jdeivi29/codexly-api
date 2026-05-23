package com.codexly.common.exception;

public class JwtExpiredException extends BaseCoreException {
    public JwtExpiredException(String message) {
        super("", "", message, 401);
    }
}
