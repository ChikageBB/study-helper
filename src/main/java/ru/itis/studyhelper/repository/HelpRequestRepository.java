package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.studyhelper.model.HelpRequest;

import java.util.List;

public interface HelpRequestRepository extends JpaRepository<HelpRequest, Long> {

    List<HelpRequest> findByStatus(HelpRequest.RequestStatus status);

    List<HelpRequest> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);

    List<HelpRequest> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    @Query("SELECT hr FROM HelpRequest hr WHERE LOWER(hr.title) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<HelpRequest> searchByTitle(@Param("q") String query);

    @Query("SELECT hr FROM HelpRequest hr ORDER BY hr.createdAt DESC")
    List<HelpRequest> findAllOrderByCreatedAtDesc();
}
