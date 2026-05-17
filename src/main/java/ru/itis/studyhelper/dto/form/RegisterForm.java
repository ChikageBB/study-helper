package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterForm {

    @NotBlank(message = "Почта обязательна")
    @Email(message = "Неверный формат почты")
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    private String password;

    @NotBlank(message = "Имя обязательно")
    @Size(min = 2, message = "Имя слишком короткое")
    private String fullName;

    private String university;
    private String faculty;

    @Min(value = 1) @Max(value = 6)
    private Integer course;
}
