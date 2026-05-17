package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ProfileForm {

    @NotBlank(message = "Имя обязательно")
    @Size(min = 2, message = "Имя слишком короткое")
    private String fullName;

    private String university;
    private String faculty;
    private Integer course;
    private String about;
    private MultipartFile avatar;
}
