package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.studyhelper.model.Subject;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long>, SubjectRepositoryCustom {

    List<Subject> findByFaculty(String faculty);

    List<Subject> findBySemester(Integer semester);

    // предметы, у которых есть хотя бы один открытый запрос помощи
    @Query("""
            SELECT DISTINCT s FROM Subject s
            WHERE s.id IN (
                SELECT hr.subject.id FROM HelpRequest hr WHERE hr.status = 'OPEN'
            )
            """)
    List<Subject> findSubjectsWithOpenRequests();

    @Query("SELECT s FROM Subject s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Subject> searchByName(@Param("q") String query);
}
