package ru.itis.studyhelper.controllers.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int statusCode = status != null ? Integer.parseInt(status.toString()) : 500;
        String msg = (message != null && !message.toString().isBlank())
                ? message.toString()
                : defaultMessage(statusCode);

        log.warn("Error page rendered: status={}, path={}, message={}", statusCode, path, msg);

        model.addAttribute("status", statusCode);
        model.addAttribute("message", msg);
        model.addAttribute("path", path);
        model.addAttribute("title", "Ошибка " + statusCode);

        return "error";
    }

    private String defaultMessage(int status) {
        return switch (status) {
            case 400 -> "Некорректный запрос";
            case 401 -> "Требуется авторизация";
            case 403 -> "Доступ запрещён";
            case 404 -> "Страница не найдена";
            case 500 -> "Внутренняя ошибка сервера";
            default -> "Что-то пошло не так";
        };
    }
}
