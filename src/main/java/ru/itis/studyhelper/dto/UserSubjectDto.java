package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.UserSubject;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSubjectDto implements Serializable {

    private Long userId;
    private String userName;

    private Long subjectId;
    private String subjectName;

    private String proficiencyLevel;
    private Boolean canHelp;

    public static UserSubjectDto from(UserSubject us) {
        return UserSubjectDto.builder()
                .userId(us.getUser() != null ? us.getUser().getId() : null)
                .userName(us.getUser() != null ? us.getUser().getFullName() : null)
                .subjectId(us.getSubject() != null ? us.getSubject().getId() : null)
                .subjectName(us.getSubject() != null ? us.getSubject().getName() : null)
                .proficiencyLevel(us.getProficiencyLevel() != null ? us.getProficiencyLevel().name() : null)
                .canHelp(us.getCanHelp())
                .build();
    }
}
