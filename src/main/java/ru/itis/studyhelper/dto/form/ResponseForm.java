package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResponseForm {

    @NotBlank(message = "Ответ не может быть пустым")
    @Size(min = 10, message = "Ответ должен быть не менее 10 символов")
    private String message;
}
