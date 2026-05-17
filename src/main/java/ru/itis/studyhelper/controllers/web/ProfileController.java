package ru.itis.studyhelper.controllers.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.dto.form.ProfileForm;
import ru.itis.studyhelper.service.MaterialService;
import ru.itis.studyhelper.service.UserService;
import ru.itis.studyhelper.service.UserSubjectService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final UserSubjectService userSubjectService;
    private final MaterialService materialService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String profile(@AuthenticationPrincipal UserDetails principal,
                          Model model) {
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("userSubjects", userSubjectService.getUserSubjects(user.getId()));
        model.addAttribute("materials", materialService.getByAuthor(user.getId()));
        model.addAttribute("isOwnProfile", true);
        return "pages/profile";
    }

    @GetMapping("/edit")
    @PreAuthorize("isAuthenticated()")
    public String editForm(@AuthenticationPrincipal UserDetails principal,
                           Model model) {
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setUniversity(user.getUniversity());
        form.setFaculty(user.getFaculty());
        form.setCourse(user.getCourse());
        form.setAbout(user.getAbout());
        model.addAttribute("profileForm", form);
        return "pages/profile-edit";
    }

    @PostMapping("/edit")
    @PreAuthorize("isAuthenticated()")
    public String edit(@Valid @ModelAttribute ProfileForm form,
                       BindingResult result,
                       @AuthenticationPrincipal UserDetails principal,
                       RedirectAttributes redirectAttributes) throws IOException {
        if (result.hasErrors()) return "pages/profile-edit";

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();

        String avatarUrl = null;
        MultipartFile avatar = form.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            Path dir = Paths.get(uploadDir, "avatars");
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
            avatar.transferTo(dir.resolve(filename));
            avatarUrl = "avatars/" + filename;
        }

        userService.updateProfile(user.getId(), form, avatarUrl);
        redirectAttributes.addFlashAttribute("message", "Профиль обновлён");
        return "redirect:/profile";
    }

    @GetMapping("/{id}")
    public String publicProfile(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal,
                                Model model) {
        UserDto user = userService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        model.addAttribute("user", user);
        model.addAttribute("userSubjects", userSubjectService.getUserSubjects(id));
        model.addAttribute("materials", materialService.getByAuthor(id));

        boolean isOwn = principal != null
                && userService.findByEmail(principal.getUsername())
                .map(u -> u.getId().equals(id))
                .orElse(false);
        model.addAttribute("isOwnProfile", isOwn);
        return "pages/profile";
    }
}
