package ru.itis.studyhelper.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import ru.itis.studyhelper.model.Subject;

import java.util.ArrayList;
import java.util.List;

public class SubjectRepositoryImpl implements SubjectRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Subject> findByFacultyAndSemesterCriteria(String faculty, Integer semester) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Subject> cq = cb.createQuery(Subject.class);
        Root<Subject> root = cq.from(Subject.class);

        List<Predicate> predicates = new ArrayList<>();

        if (faculty != null && !faculty.isBlank()) {
            predicates.add(cb.equal(root.get("faculty"), faculty));
        }
        if (semester != null) {
            predicates.add(cb.equal(root.get("semester"), semester));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("name")));

        return em.createQuery(cq).getResultList();
    }
}
