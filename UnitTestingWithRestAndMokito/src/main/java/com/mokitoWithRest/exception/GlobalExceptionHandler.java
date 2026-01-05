package com.mokitoWithRest.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;



@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BookServiceExceptionHandler.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleBookServiceExceptionHandler(BookServiceExceptionHandler ex ) {
    	Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        System.out.println(ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }
}
