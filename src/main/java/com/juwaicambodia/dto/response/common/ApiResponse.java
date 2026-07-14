package com.juwaicambodia.dto.response.common;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse <T> {

    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static<T> ApiResponse<T> ok (T data) {

        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();

    }

    public static<T> ApiResponse<T> ok (T data, String message) {

        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();

    }

    public static<T> ApiResponse<T> created (String messsage, T data) {

        return ApiResponse.<T>builder()
                .success(true)
                .message(messsage)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();

    }

    public static ApiResponse<Void> message (String message) {

        return ApiResponse.<Void>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

    }
    
}
