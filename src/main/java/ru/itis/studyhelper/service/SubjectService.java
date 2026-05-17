package ru.itis.studyhelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.studyhelper.dto.SubjectDto;
import ru.itis.studyhelper.dto.form.SubjectForm;
import ru.itis.studyhelper.model.Subject;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.SubjectRepository;
import ru.itis.studyhelper.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    @Cacheable("subjects")
    public List<SubjectDto> getAll() {
        return subjectRepository.findAll().stream().map(SubjectDto::from).toList();
    }

    public Optional<SubjectDto> findById(Long id) {
        return subjectRepository.findById(id).map(SubjectDto::from);
    }

    public List<SubjectDto> search(String query) {
        if (query == null || query.isBlank()) return getAll();
        return subjectRepository.searchByName(query).stream().map(SubjectDto::from).toList();
    }

    public List<SubjectDto> filter(String faculty, Integer semester) {
        return subjectRepository.findByFacultyAndSemesterCriteria(faculty, semester)
                .stream().map(SubjectDto::from).toList();
    }

    public List<SubjectDto> getSubjectsWithOpenRequests() {
        return subjectRepository.findSubjectsWithOpenRequests()
                .stream().map(SubjectDto::from).toList();
    }

    @Transactional
    @CacheEvict(value = "subjects", allEntries = true)
    public SubjectDto create(SubjectForm form, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Subject subject = Subject.builder()
                .name(form.getName().trim())
                .description(form.getDescription())
                .faculty(form.getFaculty())
                .semester(form.getSemester())
                .createdBy(creator)
                .build();

        Subject saved = subjectRepository.save(subject);
        log.info("Subject created: {} by user: {}", saved.getId(), creatorId);
        return SubjectDto.from(saved);
    }

    @Transactional
    @CacheEvict(value = "subjects", allEntries = true)
    public SubjectDto update(Long id, SubjectForm form) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        subject.setName(form.getName().trim());
        subject.setDescription(form.getDescription());
        subject.setFaculty(form.getFaculty());
        subject.setSemester(form.getSemester());
        return SubjectDto.from(subject);
    }

    @Transactional
    @CacheEvict(value = "subjects", allEntries = true)
    public void delete(Long id) {
        subjectRepository.deleteById(id);
        log.info("Subject deleted: {}", id);
    }
}
