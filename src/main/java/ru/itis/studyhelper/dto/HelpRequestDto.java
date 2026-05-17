package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.HelpRequest;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelpRequestDto implements Serializable {

    private Long id;
    private String title;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;

    private Long authorId;
    private String authorName;

    private Long subjectId;
    private String subjectName;

    public static HelpRequestDto from(HelpRequest hr) {
        return HelpRequestDto.builder()
                .id(hr.getId())
                .title(hr.getTitle())
                .description(hr.getDescription())
                .status(hr.getStatus() != null ? hr.getStatus().name() : null)
                .createdAt(hr.getCreatedAt())
                .closedAt(hr.getClosedAt())
                .authorId(hr.getAuthor() != null ? hr.getAuthor().getId() : null)
                .authorName(hr.getAuthor() != null ? hr.getAuthor().getFullName() : null)
                .subjectId(hr.getSubject() != null ? hr.getSubject().getId() : null)
                .subjectName(hr.getSubject() != null ? hr.getSubject().getName() : null)
                .build();
    }
}
