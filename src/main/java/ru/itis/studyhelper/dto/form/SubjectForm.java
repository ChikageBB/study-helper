package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SubjectForm {

    @NotBlank(message = "Название предмета обязательно")
    @Size(min = 2, max = 255, message = "Название от 2 до 255 символов")
    private String name;

    private String description;
    private String faculty;

    @Min(1) @Max(12)
    private Integer semester;
}
