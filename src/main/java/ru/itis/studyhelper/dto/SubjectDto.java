package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.Subject;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDto implements Serializable {

    private Long id;
    private String name;
    private String description;
    private String faculty;
    private Integer semester;
    private LocalDateTime createdAt;
    private Long createdById;
    private String createdByName;

    public static SubjectDto from(Subject s) {
        return SubjectDto.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .faculty(s.getFaculty())
                .semester(s.getSemester())
                .createdAt(s.getCreatedAt())
                .createdById(s.getCreatedBy() != null ? s.getCreatedBy().getId() : null)
                .createdByName(s.getCreatedBy() != null ? s.getCreatedBy().getFullName() : null)
                .build();
    }
}
