package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import ru.itis.studyhelper.model.Material;

@Data
public class MaterialForm {

    @NotNull(message = "Выберите предмет")
    private Long subjectId;

    @NotBlank(message = "Название обязательно")
    @Size(min = 3, max = 500, message = "Название от 3 до 500 символов")
    private String title;

    private String description;

    @NotNull(message = "Выберите тип материала")
    private Material.MaterialType materialType;

    private MultipartFile file;
    private String videoLink;
}
