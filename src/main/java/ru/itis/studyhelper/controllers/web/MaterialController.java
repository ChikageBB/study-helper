package ru.itis.studyhelper.controllers.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itis.studyhelper.dto.MaterialDto;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.dto.form.MaterialForm;
import ru.itis.studyhelper.dto.form.ReviewForm;
import ru.itis.studyhelper.model.Material;
import ru.itis.studyhelper.service.MaterialService;
import ru.itis.studyhelper.service.ReviewService;
import ru.itis.studyhelper.service.SubjectService;
import ru.itis.studyhelper.service.UserService;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
@RequestMapping("/materials")
@RequiredArgsConstructor
public class MaterialController  {

    private final MaterialService materialService;
    private final SubjectService subjectService;
    private final UserService userService;
    private final ReviewService reviewService;


    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       Model model) {
        model.addAttribute("materials", materialService.search(q));
        model.addAttribute("q", q);
        model.addAttribute("subjects", subjectService.getAll());
        return "pages/materials";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") Long id,
                          Model model) {
        MaterialDto material = materialService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        model.addAttribute("material", material);
        model.addAttribute("reviews", reviewService.getByMaterial(id));
        model.addAttribute("avgRating", reviewService.getAverageRating(id));
        model.addAttribute("reviewForm", new ReviewForm());
        return "pages/material-details";
    }

    @GetMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public String uploadForm(Model model) {
        model.addAttribute("materialForm", new MaterialForm());
        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("materialTypes", Material.MaterialType.values());
        return "pages/material-upload";
    }

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public String upload(@Valid @ModelAttribute("materialForm") MaterialForm form,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails principal,
                         Model model,
                         RedirectAttributes redirectAttributes) throws IOException {
        if (result.hasErrors()) {
            model.addAttribute("subjects", subjectService.getAll());
            model.addAttribute("materialTypes", Material.MaterialType.values());
            return "pages/material-upload";
        }

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        MaterialDto saved = materialService.upload(form, user.getId());
        redirectAttributes.addFlashAttribute("message", "Материал загружен");
        return "redirect:/materials/" + saved.getId();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
        MaterialDto material = materialService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        materialService.incrementDownloads(id);

        Path path = Paths.get(uploadDir).resolve(material.getFilePath());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + material.getFilePath() + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("isAuthenticated()")
    public String delete(@PathVariable("id") Long id,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirectAttributes) {

        MaterialDto material = materialService.findById(id).orElseThrow();
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();

        boolean isModerator = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));

        if (!material.getAuthorId().equals(user.getId()) && !isModerator) {
            redirectAttributes.addFlashAttribute("error", "Нет прав для удаления");
            return "redirect:/materials/" + id;
        }

        materialService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Материал удален");
        return "redirect:/materials";
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("isAuthenticated()")
    public String addReview(@PathVariable Long id,
                            @Valid @ModelAttribute("reviewForm") ReviewForm form,
                            BindingResult result,
                            @AuthenticationPrincipal UserDetails principal,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "redirect:/materials/" + id;

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        try {
            reviewService.addReview(id, user.getId(), form);
            redirectAttributes.addFlashAttribute("message", "Отзыв добавлен");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/materials/" + id;
    }
}
