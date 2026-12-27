package ru.university.ivanenko14.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.ivanenko14.exception.BusinessException;
import ru.university.ivanenko14.exception.ContactNotFoundException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ContactNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(ContactNotFoundException error) {
        return Map.of("message", error.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalid(BusinessException error) {
        return Map.of("message", error.getMessage());
    }
}
