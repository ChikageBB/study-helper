package ru.itis.studyhelper.controllers.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itis.studyhelper.dto.SubjectDto;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.dto.form.SubjectForm;
import ru.itis.studyhelper.model.UserSubject;
import ru.itis.studyhelper.service.*;

@Controller
@RequestMapping("/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;
    private final UserService userService;
    private final UserSubjectService userSubjectService;
    private final MaterialService materialService;
    private final HelpRequestService helpRequestService;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String faculty,
                       @RequestParam(required = false) Integer semester,
                       Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("subjects", subjectService.search(q));
        } else if (faculty != null || semester != null) {
            model.addAttribute("subjects", subjectService.filter(faculty, semester));
        } else {
            model.addAttribute("subjects", subjectService.getAll());
        }
        model.addAttribute("q", q);
        model.addAttribute("faculty", faculty);
        model.addAttribute("semester", semester);
        return "pages/subjects";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model,
                         @AuthenticationPrincipal UserDetails principal) {
        SubjectDto subject = subjectService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));
        model.addAttribute("subject", subject);
        model.addAttribute("helpers", userSubjectService.getHelpers(id));
        model.addAttribute("materials", materialService.getBySubject(id));
        model.addAttribute("helpers", helpRequestService.getBySubject(id));

        if (principal != null) {
            UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
            model.addAttribute("hasSubject", userSubjectService.hasSubject(user.getId(), id));
        }
        return "pages/subject-details";
    }

    @GetMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public String addForm(Model model) {
        model.addAttribute("subjectForm", new SubjectForm());
        return "pages/subject-add";
    }

    @PostMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public String add(@Valid @ModelAttribute("subjectForm") SubjectForm form,
                      BindingResult result,
                      @AuthenticationPrincipal UserDetails principal,
                      RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "pages/subject-add";

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        SubjectDto subject = subjectService.create(form, user.getId());
        redirectAttributes.addFlashAttribute("message", "Предмет создан");
        return "redirect:/subjects/" + subject.getId();
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('MODERATOR')")
    public String edit(@PathVariable("id") Long id,
                       @Valid @ModelAttribute("subjectForm") SubjectForm form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "pages/subject-edit";
        subjectService.update(id, form);
        redirectAttributes.addFlashAttribute("message", "Предмет обновлён");
        return "redirect:/subjects/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('MODERATOR')")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        subjectService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Предмет удален");
        return "redirect:/subjects";
    }

    @PostMapping("/{id}/subscribe")
    @PreAuthorize("isAuthenticated()")
    public String subscribe(@PathVariable("id") Long id,
                            @RequestParam String proficiencyLevel,
                            @RequestParam(defaultValue = "false") boolean canHelp,
                            @AuthenticationPrincipal UserDetails principal,
                            RedirectAttributes redirectAttributes) {
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        userSubjectService.add(user.getId(), id, UserSubject.ProficiencyLevel.valueOf(proficiencyLevel), canHelp);
        redirectAttributes.addFlashAttribute("message", "Предмет добавлен");
        return "redirect:/subjects/" + id;
    }

    @PostMapping("/{id}/unsubscribe")
    @PreAuthorize("isAuthenticated()")
    public String unsubscribe(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails principal,
                              RedirectAttributes redirectAttributes) {
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        userSubjectService.remove(user.getId(), id);
        redirectAttributes.addFlashAttribute("message", "Предмет удалён из профиля");
        return "redirect:/subjects/" + id;
    }
}
