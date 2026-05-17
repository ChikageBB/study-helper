package ru.itis.studyhelper.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.studyhelper.dto.form.ProfileForm;
import ru.itis.studyhelper.dto.form.RegisterForm;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.model.User;
import ru.itis.studyhelper.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final EmailNotificationService emailService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDto register(RegisterForm form) {
        log.info("Registration attempt for email: {}", form.getEmail());

        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Почта уже зарегистрирована");
        }

        User user = User.builder()
                .email(form.getEmail())
                .passwordHash(passwordEncoder.encode(form.getPassword()))
                .fullName(form.getFullName())
                .university(form.getUniversity())
                .faculty(form.getFaculty())
                .course(form.getCourse())
                .build();

        User saved = userRepository.save(user);
        log.info("User registered: {} with id: {}", saved.getEmail(), saved.getId());
        emailService.sendWelcomeEmail(saved.getEmail(), saved.getFullName());
        return UserDto.from(user);
    }

    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id).map(UserDto::from);
    }

    public Optional<UserDto> findByEmail(String email) {
        return userRepository.findByEmail(email).map(UserDto::from);
    }

    @Transactional
    public void updateProfile(Long userId, ProfileForm form, String avatarUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        user.setFullName(form.getFullName());
        user.setUniversity(form.getUniversity());
        user.setFaculty(form.getFaculty());
        user.setCourse(form.getCourse());
        user.setAbout(form.getAbout());
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
    }

    @Transactional
    public void addReputationPoints(Long userId, int points) {
        userRepository.addReputationPoints(userId, points);
    }

    public List<UserDto> getTopActiveUsers() {
        return userRepository.findTopActiveUsersByReputation()
                .stream().map(UserDto::from).toList();
    }
}
