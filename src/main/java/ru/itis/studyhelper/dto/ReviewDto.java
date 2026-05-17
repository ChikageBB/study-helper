package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.Review;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto implements Serializable {

    private Long id;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    private Long reviewerId;
    private String reviewerName;

    private Long materialId;

    public static ReviewDto from(Review r) {
        return ReviewDto.builder()
                .id(r.getId())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .reviewerId(r.getReviewer() != null ? r.getReviewer().getId() : null)
                .reviewerName(r.getReviewer() != null ? r.getReviewer().getFullName() : null)
                .materialId(r.getMaterial() != null ? r.getMaterial().getId() : null)
                .build();
    }
}
