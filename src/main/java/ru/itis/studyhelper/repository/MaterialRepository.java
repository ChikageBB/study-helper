package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.studyhelper.model.Material;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findBySubjectIdOrderByUploadDateDesc(Long subjectId);

    List<Material> findByAuthorIdOrderByUploadDateDesc(Long authorId);

    @Query("SELECT m FROM Material m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Material> searchByTitle(@Param("q") String query);

    @Modifying
    @Query("UPDATE Material m SET m.downloadsCount = m.downloadsCount + 1 WHERE m.id = :id")
    void incrementDownloadsCount(@Param("id") Long id);
}
