package com.capgemini.classicmodelbusiness.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuccessResponse {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate timeStamp;
    private String message;

    public SuccessResponse(String message) {
        this.timeStamp = LocalDate.now();
        this.message = message;
    }
}

