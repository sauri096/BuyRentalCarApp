package com.mlv.cars.controller;

import com.mlv.cars.dto.RegisterDto;
import com.mlv.cars.model.User;
import com.mlv.cars.service.UserService;
import com.mlv.cars.session.UserSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserSession userSession;

    // ── Login ──────────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (userSession.isAuthenticated()) {
            return "redirect:/car/list";
        }
        if ("unauthorized".equals(error)) {
            model.addAttribute("error", "Accès refusé. Droits administrateur requis.");
        } else if ("logout".equals(error)) {
            model.addAttribute("info", "Déconnexion réussie.");
        } else if (error != null) {
            model.addAttribute("error", "Identifiants incorrects.");
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          RedirectAttributes redirectAttrs) {
        return userService.authenticate(username, password)
                .map(user -> {
                    userSession.login(user.getId(), user.getUsername(), user.getRole());
                    return "redirect:/car/list";
                })
                .orElseGet(() -> {
                    redirectAttrs.addAttribute("error", "invalid");
                    return "redirect:/auth/login";
                });
    }

    // ── Logout ─────────────────────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout() {
        userSession.logout();
        return "redirect:/auth/login?error=logout";
    }

    // ── Register ───────────────────────────────────────────────────────────
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerDto") RegisterDto dto,
                             BindingResult result,
                             Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        if (!dto.passwordsMatch()) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas.");
            return "auth/register";
        }
        if (userService.usernameExists(dto.getUsername())) {
            model.addAttribute("error", "Ce nom d'utilisateur est déjà pris.");
            return "auth/register";
        }
        if (userService.emailExists(dto.getEmail())) {
            model.addAttribute("error", "Cet email est déjà utilisé.");
            return "auth/register";
        }

        User user = userService.register(dto);
        userSession.login(user.getId(), user.getUsername(), user.getRole());
        return "redirect:/car/list";
    }
}
