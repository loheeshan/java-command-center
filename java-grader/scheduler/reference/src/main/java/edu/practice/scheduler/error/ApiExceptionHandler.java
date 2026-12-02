package edu.practice.scheduler.error;

import edu.practice.scheduler.dto.ApiError;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// TASK 4 (5 marks): turn exceptions into HTTP 400 / 404 / 409 with an ApiError
@RestControllerAdvice
public class ApiExceptionHandler {

    // 400 - bad input
    @ExceptionHandler({IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> badRequest(Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("BAD_REQUEST", e.getMessage()));
    }

    // 404 - unknown workload id
    @ExceptionHandler(WorkloadNotFoundException.class)
    public ResponseEntity<ApiError> notFound(WorkloadNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", e.getMessage()));
    }

    // 409 - same runKey, different values
    @ExceptionHandler(CommitConflictException.class)
    public ResponseEntity<ApiError> conflict(CommitConflictException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("CONFLICT", e.getMessage()));
    }
}
