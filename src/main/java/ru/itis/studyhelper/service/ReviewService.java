package ru.itis.studyhelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.studyhelper.dto.ReviewDto;
import ru.itis.studyhelper.dto.form.ReviewForm;
import ru.itis.studyhelper.model.Material;
import ru.itis.studyhelper.model.Review;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.MaterialRepository;
import ru.itis.studyhelper.repository.ReviewRepository;
import ru.itis.studyhelper.repository.UserRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;

    public List<ReviewDto> getByMaterial(Long materialId) {
        return reviewRepository.findByMaterialId(materialId)
                .stream().map(ReviewDto::from).toList();
    }

    public Double getAverageRating(Long materialId) {
        return reviewRepository.findAverageRatingByMaterialId(materialId);
    }

    @Transactional
    public ReviewDto addReview(Long materialId, Long reviewerId, ReviewForm form) {
        if (reviewRepository.findByMaterialIdAndReviewerId(materialId, reviewerId).isPresent()) {
            throw new IllegalStateException("Вы уже оставили отзыв на этот материал");
        }

        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Review review = Review.builder()
                .material(material)
                .reviewer(reviewer)
                .rating(form.getRating())
                .comment(form.getComment())
                .build();

        return ReviewDto.from(reviewRepository.save(review));
    }
}
