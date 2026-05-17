package ru.itis.studyhelper.dto.form;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewForm {

    @NotNull
    @Min(1) @Max(5)
    private Integer rating;

    @Size(max = 1000)
    private String comment;
}
