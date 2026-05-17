package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itis.studyhelper.model.Response;

import java.util.List;

public interface ResponseRepository extends JpaRepository<Response, Long> {

    List<Response> findByHelpRequestIdOrderByCreatedAtAsc(Long helpRequestId);

    List<Response> findByResponderId(Long responderId);
}
