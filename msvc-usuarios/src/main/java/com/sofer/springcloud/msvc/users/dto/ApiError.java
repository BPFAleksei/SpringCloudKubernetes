package com.sofer.springcloud.msvc.users.dto;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;

public class ApiError {
    private String message;
    private Map<String, String> errors;

    public ApiError() {}

    public ApiError(String message) {
        this.message = message;
        this.errors = null;
    }

    public ApiError(String message, Map<String, String> errors) {
        this.message = message;
        this.errors = errors;
    }

    public static ApiError fromBindingResult(BindingResult result) {
        Map<String, String> errorsMap = new HashMap<>();
        for (FieldError fe : result.getFieldErrors()) {
            errorsMap.put(fe.getField(), "Field " + fe.getField() + " - " + fe.getDefaultMessage());
        }
        return new ApiError("Validation errors", errorsMap);
    }

    public static ApiError fromMessage(String message) {
        return new ApiError(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
