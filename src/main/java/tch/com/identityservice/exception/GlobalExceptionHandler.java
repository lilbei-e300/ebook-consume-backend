package tch.com.identityservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tch.com.identityservice.dto.response.ApiResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<String>> handleAppException(AppException ex) {
        log.error("App Exception: {}", ex.getMessage());
        return new ResponseEntity<>(
                ApiResponse.error(ex.getErrorCode().getStatus().value(), ex.getMessage()),
                ex.getErrorCode().getStatus());
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<String>> handleCustomException(CustomException ex) {
        log.error("Custom Exception: {}", ex.getMessage());
        return new ResponseEntity<>(
                ApiResponse.error(ex.getStatus().value(), ex.getMessage()),
                ex.getStatus());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.error("Resource Not Found Exception: {}", ex.getMessage());
        return new ResponseEntity<>(
                ApiResponse.error(HttpStatus.NOT_FOUND.value(), ex.getMessage()),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNoResourceFoundException(NoResourceFoundException ex) {
        log.error("No Resource Found Exception: {}", ex.getMessage());
        log.debug("Resource path không tìm thấy - exception type: {}, chi tiết: {}",
                ex.getClass().getName(), ex.toString());

        // Kiểm tra lỗi là do URI không tồn tại hay do tài nguyên tĩnh không tìm thấy
        String errorMsg = ex.getMessage();
        if (errorMsg.contains("No static resource")) {
            log.warn("Có vẻ như Spring đang tìm kiếm tài nguyên tĩnh cho yêu cầu API: {}", errorMsg);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), "Không tìm thấy tài nguyên: " + ex.getMessage()));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        Set<HttpMethod> supportedMethods = ex.getSupportedHttpMethods();
        String supportedMethodsStr = supportedMethods != null ? supportedMethods.toString()
                : "không có phương thức hỗ trợ";

        log.error("Method Not Supported Exception: {} cho URL: {}, các phương thức hỗ trợ: {}",
                ex.getMessage(), ex.getMessage().split("'")[1], supportedMethodsStr);

        String message = "Phương thức không được hỗ trợ: " + ex.getMethod() +
                ". Hãy sử dụng: " + supportedMethodsStr;

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResponse.error(HttpStatus.METHOD_NOT_ALLOWED.value(), message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.error(HttpStatus.BAD_REQUEST.value(), "Lỗi validation");
        response.setData(errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGlobalException(Exception ex) {
        log.error("Global Exception: ", ex);
        return new ResponseEntity<>(
                ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Đã xảy ra lỗi: " + ex.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
