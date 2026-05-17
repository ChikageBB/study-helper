package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itis.studyhelper.model.UserSubject;
import ru.itis.studyhelper.model.UserSubjectId;

import java.util.List;

public interface UserSubjectRepository extends JpaRepository<UserSubject, UserSubjectId> {

    List<UserSubject> findByUserId(Long userId);

    List<UserSubject> findBySubjectId(Long subjectId);

    boolean existsByUserIdAndSubjectId(Long userId, Long subjectId);

    List<UserSubject> findBySubjectIdAndCanHelpTrue(Long subjectId);
}
