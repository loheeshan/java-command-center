package edu.practice.scheduler.error;

import org.springframework.web.bind.annotation.RestControllerAdvice;

// TODO Task 4: turn exceptions into HTTP errors with an ApiError(code, message) body:
//   400 "BAD_REQUEST" <- IllegalArgumentException, HttpMessageNotReadableException,
//                        MissingServletRequestParameterException, MethodArgumentTypeMismatchException
//   404 "NOT_FOUND"   <- WorkloadNotFoundException
//   409 "CONFLICT"    <- CommitConflictException
@RestControllerAdvice
public class ApiExceptionHandler {
}
