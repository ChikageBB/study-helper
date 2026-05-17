package ru.itis.studyhelper.controllers.web;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itis.studyhelper.dto.form.RegisterForm;
import ru.itis.studyhelper.service.UserService;

@Controller
@RequiredArgsConstructor
public class AuthController  {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String expired,
                            Model model) {
        if (error != null) model.addAttribute("error", "Неверная почта или пароль");
        if (logout != null) model.addAttribute("message", "Вы вышли из системы");
        if (expired != null) model.addAttribute("error", "Сессия истекла, войдите снова");
        return "pages/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "pages/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "pages/register";
        }

        try {
            userService.register(form);
            redirectAttributes.addFlashAttribute("message", "Регистрация успешна! Войдите в аккаунт");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());      // ← вот эта строка
            model.addAttribute("email", form.getEmail());
            model.addAttribute("fullName", form.getFullName());
            model.addAttribute("university", form.getUniversity());
            model.addAttribute("faculty", form.getFaculty());
            model.addAttribute("course", form.getCourse());
            return "pages/register";
        }
    }
}
