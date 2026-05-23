package com.codexly.common.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ResponseDto<T> {
    private int code;
    private String message;
    private T data;
}
