package com.ps07.solar.lead.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.ps07.solar.lead.service.LeadSubmissionException;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = LeadApiController.class)
class LeadApiErrors {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(
                error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail result = response(HttpStatus.BAD_REQUEST, "Check the submitted values and try again.");
        result.setProperty("fieldErrors", errors);
        return result;
    }

    @ExceptionHandler(LeadSubmissionException.class)
    ProblemDetail submission(LeadSubmissionException exception) {
        ProblemDetail result = response(HttpStatus.BAD_REQUEST, exception.getMessage());
        result.setProperty("fieldErrors", Map.of(exception.getField(), exception.getMessage()));
        return result;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail malformed() {
        return response(HttpStatus.BAD_REQUEST, "Check the request format and values.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail status(ResponseStatusException exception) {
        ProblemDetail result = exception.getBody();
        result.setProperty("message", exception.getReason());
        return result;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail conflict() {
        return response(HttpStatus.CONFLICT, "This lead changed. Reload it and try again.");
    }

    private static ProblemDetail response(HttpStatus status, String message) {
        ProblemDetail result = ProblemDetail.forStatusAndDetail(status, message);
        result.setProperty("message", message);
        return result;
    }
}
