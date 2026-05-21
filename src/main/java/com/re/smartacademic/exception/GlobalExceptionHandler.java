package com.re.smartacademic.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    // ----------------------------------------------------------------
    // Bean Validation lỗi (@Valid) → trả về lỗi từng field
    // ----------------------------------------------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationErrors(MethodArgumentNotValidException ex, Model model) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field   = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        model.addAttribute("validationErrors", errors);
        log.warn("Validation failed: {}", errors);
        return "error/400";
    }

    // ----------------------------------------------------------------
    // Không tìm thấy resource → 404
    // ----------------------------------------------------------------
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        log.warn("Resource not found: {}", ex.getMessage());
        return "error/404";
    }

    // ----------------------------------------------------------------
    // Xung đột lịch → redirect về form với thông báo lỗi
    // ----------------------------------------------------------------
    @ExceptionHandler(ConflictScheduleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleConflict(ConflictScheduleException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        log.warn("Schedule conflict: {}", ex.getMessage());
        return "student/book-session";
    }

    // ----------------------------------------------------------------
    // Đặt lịch ngày quá khứ → redirect về form
    // ----------------------------------------------------------------
    @ExceptionHandler(PastDateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handlePastDate(PastDateException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "student/book-session";
    }

    // ----------------------------------------------------------------
    // Không đủ tồn kho → trang lỗi với thông báo
    // ----------------------------------------------------------------
    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInsufficientStock(InsufficientStockException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        log.warn("Insufficient stock: {}", ex.getMessage());
        return "error/400";
    }

    // ----------------------------------------------------------------
    // Hủy lịch không hợp lệ (quá 24h) → redirect về danh sách
    // ----------------------------------------------------------------
    @ExceptionHandler(CancellationNotAllowedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleCancellationNotAllowed(CancellationNotAllowedException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "student/my-sessions";
    }

    // ----------------------------------------------------------------
    // Lỗi không xác định → 500
    // ----------------------------------------------------------------
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex, Model model) {
        model.addAttribute("errorMessage", "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.");
        log.error("Unhandled exception: ", ex);
        return "error/500";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNoResource() {
        // im lặng, không log, không trả view
    }
}