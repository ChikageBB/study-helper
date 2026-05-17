package ru.itis.studyhelper.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.studyhelper.dto.HelpRequestDto;
import ru.itis.studyhelper.dto.form.HelpRequestForm;
import ru.itis.studyhelper.dto.ResponseDto;
import ru.itis.studyhelper.dto.form.ResponseForm;
import ru.itis.studyhelper.model.HelpRequest;
import ru.itis.studyhelper.model.Response;
import ru.itis.studyhelper.model.Subject;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.HelpRequestRepository;
import ru.itis.studyhelper.repository.ResponseRepository;
import ru.itis.studyhelper.repository.SubjectRepository;
import ru.itis.studyhelper.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HelpRequestService {

    private final HelpRequestRepository helpRequestRepository;
    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final EmailNotificationService emailService;
    private final UserService userService;

    public Optional<HelpRequestDto> findById(Long id) {
        return helpRequestRepository.findById(id).map(HelpRequestDto::from);
    }

    public List<HelpRequestDto> getAll() {
        return helpRequestRepository.findAllOrderByCreatedAtDesc()
                .stream().map(HelpRequestDto::from).toList();
    }

    public List<HelpRequestDto> getByStatus(HelpRequest.RequestStatus status) {
        return helpRequestRepository.findByStatus(status)
                .stream().map(HelpRequestDto::from).toList();
    }

    public List<HelpRequestDto> getBySubject(Long subjectId) {
        return helpRequestRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId)
                .stream().map(HelpRequestDto::from).toList();
    }

    public List<HelpRequestDto> getByAuthor(Long authorId) {
        return helpRequestRepository.findByAuthorIdOrderByCreatedAtDesc(authorId)
                .stream().map(HelpRequestDto::from).toList();
    }

    public List<HelpRequestDto> search(String query) {
        if (query == null || query.isBlank()) return getAll();
        return helpRequestRepository.searchByTitle(query)
                .stream().map(HelpRequestDto::from).toList();
    }

    public List<ResponseDto> getResponses(Long helpRequestId) {
        return responseRepository.findByHelpRequestIdOrderByCreatedAtAsc(helpRequestId)
                .stream().map(ResponseDto::from).toList();
    }

    @Transactional
    public HelpRequestDto create(HelpRequestForm form, Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Subject subject = subjectRepository.findById(form.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        HelpRequest request = HelpRequest.builder()
                .author(author)
                .subject(subject)
                .title(form.getTitle())
                .description(form.getDescription())
                .build();

        HelpRequest saved = helpRequestRepository.save(request);
        log.atInfo()
                .setMessage("Help request created")
                .addKeyValue("id", saved.getId())
                .addKeyValue("authorId", authorId)
                .log();

        return HelpRequestDto.from(saved);
    }

    @Transactional
    public void update(Long id, HelpRequestForm form) {
        HelpRequest request = helpRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));
        Subject subject = subjectRepository.findById(form.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        request.setTitle(form.getTitle());
        request.setDescription(form.getDescription());
        request.setSubject(subject);
    }

    @Transactional
    public void delete(Long id) {
        helpRequestRepository.deleteById(id);
    }

    @Transactional
    public ResponseDto addResponse(Long helpRequestId, Long responderId, ResponseForm form) {
        HelpRequest request = helpRequestRepository.findById(helpRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));

        if (request.getStatus() == HelpRequest.RequestStatus.CLOSED) {
            throw new IllegalStateException("Нельзя отвечать на закрытый запрос");
        }
        if (request.getAuthor().getId().equals(responderId)) {
            throw new IllegalStateException("Нельзя отвечать на собственный запрос");
        }

        User responder = userRepository.findById(responderId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Response response = Response.builder()
                .helpRequest(request)
                .responder(responder)
                .message(form.getMessage())
                .build();

        if (request.getStatus() == HelpRequest.RequestStatus.OPEN) {
            request.setStatus(HelpRequest.RequestStatus.IN_PROGRESS);
        }

        Response saved = responseRepository.save(response);

        emailService.sendResponseNotification(
                request.getAuthor().getEmail(),
                request.getAuthor().getFullName(),
                request.getTitle()
        );

        return  ResponseDto.from(saved);
    }

    @Transactional
    public void acceptResponse(Long helpRequestId, Long responseId, Long authorId) {
        HelpRequest request = helpRequestRepository.findById(helpRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));

        if (!request.getAuthor().getId().equals(authorId)) {
            throw new IllegalStateException("Только автор может принять ответ");
        }
        if (request.getStatus() == HelpRequest.RequestStatus.CLOSED) {
            throw new IllegalStateException("Запрос уже закрыт");
        }

        Response response = responseRepository.findById(responseId)
                .orElseThrow(() -> new IllegalArgumentException("Ответ не найден"));

        response.setIsAccepted(true);
        request.setStatus(HelpRequest.RequestStatus.CLOSED);
        request.setClosedAt(LocalDateTime.now());

        userService.addReputationPoints(response.getResponder().getId(), 20);
        log.info("Response {} accepted for request {}", responseId, helpRequestId);
    }
}
