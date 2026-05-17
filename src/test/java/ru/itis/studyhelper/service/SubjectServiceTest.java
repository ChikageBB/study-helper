package ru.itis.studyhelper.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.studyhelper.dto.SubjectDto;
import ru.itis.studyhelper.dto.form.SubjectForm;
import ru.itis.studyhelper.model.Subject;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.SubjectRepository;
import ru.itis.studyhelper.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubjectServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SubjectService subjectService;

    private User creator;
    private Subject subject;

    private final Long CREATOR_ID = 1L;
    private final String CREATOR_EMAIL = "test@test.com";
    private final String CREATOR_FULLNAME = "Test User";

    private final Long SUBJECT_ID = 10L;
    private final String SUBJECT_NAME = "Математический анализ";
    private final String SUBJECT_DESCRIPTION = "Описание";
    private final String SUBJECT_FACULTY = "ФКН";
    private final Integer SUBJECT_SEMESTER = 1;

    @BeforeEach
    void setUp() {
        creator = User.builder()
                .id(CREATOR_ID)
                .email(CREATOR_EMAIL)
                .fullName(CREATOR_FULLNAME).build();

        subject = Subject.builder()
                .id(SUBJECT_ID)
                .name(SUBJECT_NAME)
                .description(SUBJECT_DESCRIPTION)
                .faculty(SUBJECT_FACULTY)
                .semester(SUBJECT_SEMESTER)
                .createdBy(creator)
                .build();
    }

    @Test
    void getAll_returnsMappedDtos() {

        when(subjectRepository.findAll()).thenReturn(List.of(subject));

        List<SubjectDto> result = subjectService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Математический анализ");
        assertThat(result.get(0).getId()).isEqualTo(10L);
        verify(subjectRepository).findAll();
    }

    @Test
    void findById_existing_returnsDto() {
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(subject));

        Optional<SubjectDto> result = subjectService.findById(SUBJECT_ID);

        assertThat(result).isPresent();
        assertThat(result.get().getFaculty()).isEqualTo(SUBJECT_FACULTY);
    }

    @Test
    void findById_missing_returnsEmpty() {

        when(subjectRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<SubjectDto> result = subjectService.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    void search_blankQuery_callsGetAll() {

        when(subjectRepository.findAll()).thenReturn(List.of(subject));

        List<SubjectDto> result = subjectService.search(" ");

        assertThat(result).hasSize(1);
        verify(subjectRepository).findAll();
        verify(subjectRepository, never()).searchByName(any());
    }

    @Test
    void search_withQuery_usesRepoSearch() {
        when(subjectRepository.searchByName("матан")).thenReturn(List.of(subject));

        List<SubjectDto> result = subjectService.search("матан");

        assertThat(result).hasSize(1);
        verify(subjectRepository).searchByName("матан");
    }

    @Test
    void create_validForm_savesAndReturnsDto() {
        SubjectForm form = new SubjectForm();
        form.setName("Новый предмет");
        form.setDescription("desc");
        form.setFaculty("ФКН");
        form.setSemester(2);

        when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.of(creator));
        when(subjectRepository.save(any(Subject.class))).thenAnswer(inv -> {
            Subject subject = inv.getArgument(0);
            subject.setId(20L);
            return subject;
        });

        SubjectDto result = subjectService.create(form, 1L);

        assertThat(result.getId()).isEqualTo(20L);
        assertThat(result.getName()).isEqualTo("Новый предмет");
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    void create_unknownUser_throws() {
        SubjectForm form = new SubjectForm();
        form.setName("X");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subjectService.create(form, 999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Пользователь");
    }

    @Test
    void update_existing_updatesFields() {
        SubjectForm form = new SubjectForm();
        form.setName("Updated");
        form.setDescription("new desc");
        form.setFaculty("ФФ");
        form.setSemester(3);

        when(subjectRepository.findById(10L)).thenReturn(Optional.of(subject));

        SubjectDto result = subjectService.update(10L, form);

        assertThat(result.getName()).isEqualTo("Updated");
        assertThat(result.getFaculty()).isEqualTo("ФФ");
        assertThat(result.getSemester()).isEqualTo(3);
    }

    @Test
    void update_missing_throws() {
        SubjectForm form = new SubjectForm();
        form.setName("X");
        when(subjectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subjectService.update(999L, form))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Предмет");
    }

    @Test
    void delete_callsRepository() {
        subjectService.delete(10L);
        verify(subjectRepository).deleteById(10L);
    }
}
