package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HelpRequestForm {

    @NotNull(message = "Выберите предмет")
    private Long subjectId;

    @NotBlank(message = "Заголовок обязателен")
    @Size(min = 5, max = 500, message = "Заголовок от 5 до 500 символов")
    private String title;

    @NotBlank(message = "Описание обязательно")
    @Size(min = 20, message = "Описание должно быть не менее 20 символов")
    private String description;
}
