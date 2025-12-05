package com.capgemini.classicmodelbusiness.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationErrorResponse {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime timeStamp;
    private String message;
    private int status;

    public ValidationErrorResponse(String message, int status) {
        this.timeStamp = LocalDateTime.now();
        this.message = message;
        this.status = status;
    }
}

