package ru.itis.studyhelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.itis.studyhelper.dto.MaterialDto;
import ru.itis.studyhelper.dto.form.MaterialForm;
import ru.itis.studyhelper.model.Material;
import ru.itis.studyhelper.model.Subject;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.MaterialRepository;
import ru.itis.studyhelper.repository.SubjectRepository;
import ru.itis.studyhelper.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public Optional<MaterialDto> findById(Long id) {
        return materialRepository.findById(id)
                .map(MaterialDto::from);
    }

    public List<MaterialDto> getAll() {
        return materialRepository.findAll().stream()
                .map(MaterialDto::from).toList();
    }

    public List<MaterialDto> getBySubject(Long subjectId) {
        return materialRepository.findBySubjectIdOrderByUploadDateDesc(subjectId)
                .stream().map(MaterialDto::from).toList();
    }

    public List<MaterialDto> getByAuthor(Long authorId) {
        return materialRepository.findByAuthorIdOrderByUploadDateDesc(authorId)
                .stream().map(MaterialDto::from).toList();
    }

    public List<MaterialDto> search(String query) {
        if (query == null || query.isBlank()) return getAll();
        return materialRepository.searchByTitle(query)
                .stream().map(MaterialDto::from).toList();
    }

    @Transactional
    public MaterialDto upload(MaterialForm form, Long authorId) throws IOException {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        Subject subject = subjectRepository.findById(form.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        String filePath = null;
        if (form.getMaterialType() == Material.MaterialType.VIDEO_LINK) {
            filePath = form.getVideoLink();
        } else if (form.getFile() != null && !form.getFile().isEmpty()) {
            filePath = saveFile(form.getFile());
        }

        Material material = Material.builder()
                .author(author)
                .subject(subject)
                .title(form.getTitle().trim())
                .description(form.getDescription())
                .materialType(form.getMaterialType())
                .filePath(filePath)
                .build();

        Material saved = materialRepository.save(material);
        log.info("Material uploaded: {} by user: {}", saved.getId(), authorId);
        return MaterialDto.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        materialRepository.deleteById(id);
        log.info("Material deleted: {}", id);
    }

    @Transactional
    public void incrementDownloads(Long id) {
        materialRepository.incrementDownloadsCount(id);
    }


    private String saveFile(MultipartFile file) throws IOException {
        Path dir = Paths.get(uploadDir);
        Files.createDirectories(dir);
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        file.transferTo(dir.resolve(filename));
        return filename;
    }
}
