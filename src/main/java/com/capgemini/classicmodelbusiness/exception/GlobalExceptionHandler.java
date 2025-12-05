package com.capgemini.classicmodelbusiness.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    /**
     * Handle ResourceNotFoundException - when a resource is not found (HTTP 404)
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ValidationErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        logger.warning("Resource not found: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ValidationErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value()));
    }

    /**
     * Handle InvalidParameterException - when invalid parameters are provided (HTTP 400)
     */
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<ValidationErrorResponse> handleInvalidParameter(InvalidParameterException ex) {
        logger.warning("Invalid parameter: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Handle validation errors from @Valid annotation (HTTP 400)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        logger.warning("Validation failed: " + ex.getMessage());
        String message = ex.getBindingResult().getAllErrors().isEmpty() ?
                "Validation failed" :
                ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(message, HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Handle type mismatch exceptions - when path/request parameters have wrong type (HTTP 400)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ValidationErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        logger.warning("Type mismatch for parameter: " + ex.getName() + " - " + ex.getMessage());
        String message = "Invalid value for parameter '" + ex.getName() + "': " + ex.getValue() +
                " (Expected type: " + ex.getRequiredType().getSimpleName() + ")";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(message, HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Handle endpoint not found (HTTP 404)
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ValidationErrorResponse> handleNotFound(NoHandlerFoundException ex) {
        logger.warning("Endpoint not found: " + ex.getRequestURL());
        String message = "Endpoint not found: " + ex.getRequestURL();
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ValidationErrorResponse(message, HttpStatus.NOT_FOUND.value()));
    }

    /**
     * Handle NullPointerException - when null values cause issues (HTTP 500)
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ValidationErrorResponse> handleNullPointerException(NullPointerException ex) {
        logger.severe("Null pointer exception: " + ex.getMessage());
        String message = "An unexpected error occurred: null reference";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ValidationErrorResponse(message, HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }

    /**
     * Handle IllegalArgumentException - when illegal arguments are passed (HTTP 400)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ValidationErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.warning("Illegal argument: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Handle IllegalStateException - when an operation is performed in an invalid state (HTTP 400)
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ValidationErrorResponse> handleIllegalStateException(IllegalStateException ex) {
        logger.warning("Illegal state: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Handle all other RuntimeExceptions (HTTP 500)
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ValidationErrorResponse> handleRuntimeException(RuntimeException ex) {
        logger.severe("Runtime exception: " + ex.getMessage());
        ex.printStackTrace();
        String message = ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ValidationErrorResponse(message, HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }

    /**
     * Handle all other Exceptions (HTTP 500)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ValidationErrorResponse> handleGenericException(Exception ex) {
        logger.severe("Unexpected exception: " + ex.getMessage());
        ex.printStackTrace();
        String message = ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ValidationErrorResponse(message, HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }

}