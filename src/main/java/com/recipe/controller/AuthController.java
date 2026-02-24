package com.recipe.controller;

import com.recipe.dto.UserRegistrationDto;
import com.recipe.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                           BindingResult result, Model model) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.user", "Пароли не совпадают");
        }
        if (userService.usernameExists(dto.getUsername())) {
            result.rejectValue("username", "error.user", "Это имя пользователя уже занято");
        }
        if (userService.emailExists(dto.getEmail())) {
            result.rejectValue("email", "error.user", "Эта почта уже зарегистрирована");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(dto);
        return "redirect:/login?registered";
    }
}
