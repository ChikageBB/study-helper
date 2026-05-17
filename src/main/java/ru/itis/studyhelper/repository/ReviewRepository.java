package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.studyhelper.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByMaterialId(Long materialId);

    Optional<Review> findByMaterialIdAndReviewerId(Long materialId, Long reviewerId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.material.id = :materialId")
    Double findAverageRatingByMaterialId(@Param("materialId") Long materialId);
}
