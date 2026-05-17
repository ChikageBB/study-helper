package ru.itis.studyhelper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.Material;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Материал из библиотеки")
@NoArgsConstructor
@AllArgsConstructor
public class MaterialDto implements Serializable {

    @Schema(description = "ID материала")
    private Long id;

    @Schema(description = "Название")
    private String title;

    @Schema(description = "Описание")
    private String description;

    @Schema(description = "Тип материала")
    private String materialType;

    @Schema(description = "Путь к файлу или ссылка")
    private String filePath;

    @Schema(description = "Количество скачиваний")
    private Integer downloadsCount;

    @Schema(description = "Дата загрузки")
    private LocalDateTime uploadDate;

    @Schema(description = "ID автора")
    private Long authorId;

    @Schema(description = "Имя автора")
    private String authorName;

    @Schema(description = "ID предмета")
    private Long subjectId;

    @Schema(description = "Название предмета")
    private String subjectName;

    public static MaterialDto from(Material m) {
        return MaterialDto.builder()
                .id(m.getId())
                .title(m.getTitle())
                .description(m.getDescription())
                .materialType(m.getMaterialType() != null ? m.getMaterialType().name() : null)
                .filePath(m.getFilePath())
                .downloadsCount(m.getDownloadsCount())
                .uploadDate(m.getUploadDate())
                .authorId(m.getAuthor() != null ? m.getAuthor().getId() : null)
                .authorName(m.getAuthor() != null ? m.getAuthor().getFullName() : null)
                .subjectId(m.getSubject() != null ? m.getSubject().getId() : null)
                .subjectName(m.getSubject() != null ? m.getSubject().getName() : null)
                .build();
    }
}
