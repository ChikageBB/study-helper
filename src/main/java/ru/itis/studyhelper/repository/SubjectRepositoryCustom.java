package ru.itis.studyhelper.repository;

import ru.itis.studyhelper.model.Subject;

import java.util.List;

public interface SubjectRepositoryCustom {
    List<Subject> findByFacultyAndSemesterCriteria(String faculty, Integer semester);
}
