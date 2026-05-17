package ru.itis.studyhelper.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users_subject")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSubject {

    @EmbeddedId
    private UserSubjectId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("subjectId")
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency_level")
    private ProficiencyLevel proficiencyLevel;

    @Column(name = "can_help")
    @Builder.Default
    private Boolean canHelp = false;

    public enum ProficiencyLevel {
        LEARNING, KNOWS, EXPERT
    }
}
