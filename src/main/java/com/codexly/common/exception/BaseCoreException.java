package com.codexly.common.exception;

import com.codexly.common.dto.ResponseDto;
import lombok.Getter;

@Getter
public abstract class BaseCoreException extends RuntimeException {
    private final int code;

    protected BaseCoreException(String serviceName, String methodName, String message, int code) {
        super(message);
        this.code = code;
    }

    public ResponseDto<Void> getResponseDto() {
        return ResponseDto.<Void>builder()
                .code(code)
                .message(getMessage())
                .build();
    }
}
