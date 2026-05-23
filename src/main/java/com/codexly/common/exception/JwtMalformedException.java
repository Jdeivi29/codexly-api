package com.codexly.common.exception;

public class JwtMalformedException extends BaseCoreException {
    public JwtMalformedException(String message) {
        super("", "", message, 401);
    }
}
