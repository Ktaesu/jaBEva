package app.quiz.api;

import app.quiz.api.Dtos.ErrorBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    public static class ApiException extends RuntimeException {
        private final HttpStatus status;
        private final String error;

        public ApiException(HttpStatus status, String error, String message) {
            super(message);
            this.status = status;
            this.error = error;
        }
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> handleApi(ApiException e) {
        return ResponseEntity.status(e.status).body(new ErrorBody(e.error, e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorBody> handleUnreadable(HttpMessageNotReadableException e) {
        return badRequest("request body is missing or malformed");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
            MethodArgumentNotValidException.class})
    ResponseEntity<ErrorBody> handleInvalid(Exception e) {
        return badRequest("invalid request");
    }

    private static ResponseEntity<ErrorBody> badRequest(String message) {
        return ResponseEntity.badRequest().body(new ErrorBody("bad_request", message));
    }
}
