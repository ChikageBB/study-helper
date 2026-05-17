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
import ru.itis.studyhelper.dto.HelpRequestDto;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.dto.form.HelpRequestForm;
import ru.itis.studyhelper.dto.form.ResponseForm;
import ru.itis.studyhelper.model.*;
import ru.itis.studyhelper.service.HelpRequestService;
import ru.itis.studyhelper.service.SubjectService;
import ru.itis.studyhelper.service.UserService;


@Controller
@RequestMapping("/requests")
@RequiredArgsConstructor
public class HelpRequestController {


    private final HelpRequestService helpRequestService;
    private final SubjectService subjectService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String status,
                       Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("requests", helpRequestService.search(q));
        } else if (status != null && !status.isBlank()) {
            model.addAttribute("requests", helpRequestService.getByStatus(
                    HelpRequest.RequestStatus.valueOf(status.toUpperCase())
            ));
        } else {
            model.addAttribute("requests", helpRequestService.getAll());
        }
        model.addAttribute("statuses", HelpRequest.RequestStatus.values());
        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        return "pages/request";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        HelpRequestDto helpRequest = helpRequestService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));

        model.addAttribute("helpRequest", helpRequest);
        model.addAttribute("responses", helpRequestService.getResponses(id));
        model.addAttribute("responseForm", new ResponseForm());
        return "pages/request-details";
    }

    @GetMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public String createForm(Model model) {
        model.addAttribute("helpRequestForm", new HelpRequestForm());
        model.addAttribute("subjects", subjectService.getAll());
        return "pages/request-create";
    }

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public String create(@Valid @ModelAttribute("helpRequestForm") HelpRequestForm form,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails principal,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("subjects", subjectService.getAll());
            return "pages/request-create";
        }

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        HelpRequestDto saved = helpRequestService.create(form, user.getId());
        redirectAttributes.addFlashAttribute("message", "Запрос создан");
        return "redirect:/requests/" + saved.getId();
    }

    @PostMapping("/{id}/respond")
    @PreAuthorize("isAuthenticated()")
    public String respond(@PathVariable("id") Long id,
                          @Valid @ModelAttribute("responseForm") ResponseForm form,
                          BindingResult result,
                          @AuthenticationPrincipal UserDetails principal,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Ответ слишком короткий");
            return "redirect:/requests/" + id;
        }

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        try {
            helpRequestService.addResponse(id, user.getId(), form);
            redirectAttributes.addFlashAttribute("message", "Ответ отправлен");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/requests/" + id;
    }

    @PostMapping("/{requestId}/accept/{respondId}")
    @PreAuthorize("isAuthenticated()")
    public String accept(@PathVariable Long requestId,
                         @PathVariable Long respondId,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirectAttributes) {

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        try {
            helpRequestService.acceptResponse(requestId, respondId, user.getId());
            redirectAttributes.addFlashAttribute("message", "Ответ принят, вопрос закрыт");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/requests/" + requestId;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirectAttributes) {

        HelpRequestDto request = helpRequestService.findById(id).orElseThrow();
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();

        boolean isModerator = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));

        if (!request.getAuthorId().equals(user.getId()) && !isModerator) {
            redirectAttributes.addFlashAttribute("error", "Нет прав для удаления");
            return "redirect:/requests/" + id;
        }

        helpRequestService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Запрос удален");
        return "redirect:/requests";
    }
}
