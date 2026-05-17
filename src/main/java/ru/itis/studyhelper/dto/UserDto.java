package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.User;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto implements Serializable {

    private Long id;
    private String email;
    private String fullName;
    private String university;
    private String faculty;
    private Integer course;
    private Integer reputationPoints;
    private LocalDateTime registrationDate;
    private String avatarUrl;
    private String about;
    private String role; // "USER" или "MODERATOR"

    public static UserDto from(User u) {
        return UserDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .university(u.getUniversity())
                .faculty(u.getFaculty())
                .course(u.getCourse())
                .reputationPoints(u.getReputationPoints())
                .registrationDate(u.getRegistrationDate())
                .avatarUrl(u.getAvatarUrl())
                .about(u.getAbout())
                .role(u.getRole() != null ? u.getRole().name() : "USER")
                .build();
    }
}
