package ru.itis.studyhelper.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleNotFound(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Not found: {}", ex.getMessage());
        return respond(request, HttpStatus.NOT_FOUND, "Не найдено", ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public Object handleBadRequest(IllegalStateException ex, HttpServletRequest request) {
        log.warn("Bad request: {}", ex.getMessage());
        return respond(request, HttpStatus.BAD_REQUEST, "Некорректный запрос", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Access denied: {}", ex.getMessage());
        return respond(request, HttpStatus.FORBIDDEN, "Нет доступа", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Object handleAny(Exception ex, HttpServletRequest request) {
        log.error("Internal error", ex);
        return respond(request, HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера", "Что-то пошло не так");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Validation failed: {}", msg);
        return respond(request, HttpStatus.BAD_REQUEST, "Ошибка валидации", msg);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleUpload(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return respond(request, HttpStatus.PAYLOAD_TOO_LARGE, "Слишком большой файл", ex.getMessage());
    }

    private Object respond(HttpServletRequest req, HttpStatus status, String title, String message) {
        if (isAjax(req)) {
            return ResponseEntity.status(status)
                    .body(Map.of("error", message != null ? message : title));
        }
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(status);
        mv.addObject("title", title);
        mv.addObject("message", message);
        return mv;
    }

    private boolean isAjax(HttpServletRequest req) {
        String xrw = req.getHeader("X-Requested-With");
        String accept = req.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(xrw)
                || (accept != null && accept.contains("application/json"))
                || req.getRequestURI().startsWith("/api/");
    }
}
