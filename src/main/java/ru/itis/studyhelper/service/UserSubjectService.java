package ru.itis.studyhelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.studyhelper.dto.SubjectDto;
import ru.itis.studyhelper.dto.UserSubjectDto;
import ru.itis.studyhelper.model.Subject;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.model.UserSubject;
import ru.itis.studyhelper.model.UserSubjectId;
import ru.itis.studyhelper.repository.SubjectRepository;
import ru.itis.studyhelper.repository.UserRepository;
import ru.itis.studyhelper.repository.UserSubjectRepository;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSubjectService {

    private final UserSubjectRepository userSubjectRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;


    public List<UserSubjectDto> getUserSubjects(Long userId) {
        return userSubjectRepository.findByUserId(userId)
                .stream().map(UserSubjectDto::from).toList();
    }

    public List<SubjectDto> getAvailableSubjects(Long userId) {
        List<Long> alreadyAdded = userSubjectRepository.findByUserId(userId)
                .stream().map(us -> us.getId().getSubjectId()).toList();

        return subjectRepository.findAll().stream()
                .filter(s -> !alreadyAdded.contains(s.getId()))
                .map(SubjectDto::from)
                .toList();
    }

    public boolean hasSubject(Long userId, Long subjectId) {
        return userSubjectRepository.existsByUserIdAndSubjectId(userId, subjectId);
    }

    @Transactional
    public void add(Long userId, Long subjectId,
                    UserSubject.ProficiencyLevel level, boolean canHelp) {

        if (level == UserSubject.ProficiencyLevel.LEARNING && canHelp) {
            throw new IllegalStateException("Нельзя помогать на уровне 'Изучаю'");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        UserSubject us = UserSubject.builder()
                .id(new UserSubjectId(userId, subjectId))
                .user(user)
                .subject(subject)
                .proficiencyLevel(level)
                .canHelp(canHelp)
                .build()   ;


        userSubjectRepository.save(us);
        log.info("User {} added subject {}", userId, subjectId);
    }

    @Transactional
    public void remove(Long userId, Long subjectId) {
        userSubjectRepository.deleteById(new UserSubjectId(userId, subjectId));
        log.info("User {} removed subject {}", userId, subjectId);
    }

    public List<UserSubjectDto> getHelpers(Long subjectId) {
        return userSubjectRepository.findBySubjectIdAndCanHelpTrue(subjectId)
                .stream().map(UserSubjectDto::from).toList();
    }
}
