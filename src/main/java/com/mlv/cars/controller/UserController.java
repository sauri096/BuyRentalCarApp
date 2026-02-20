package com.mlv.cars.controller;

import com.mlv.cars.model.User;
import com.mlv.cars.service.BankAccountService;
import com.mlv.cars.service.UserService;
import com.mlv.cars.session.UserSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final BankAccountService bankAccountService;
    private final UserSession userSession;

    @GetMapping("/profile")
    public String profile(Model model) {
        User user = userService.findById(userSession.getUserId())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable"));
        model.addAttribute("user", user);
        model.addAttribute("username", userSession.getUsername());
        model.addAttribute("isAdmin", userSession.isAdmin());
        return "user/profile";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam BigDecimal amount, RedirectAttributes redirectAttrs) {
        try {
            User user = userService.findById(userSession.getUserId()).orElseThrow();
            bankAccountService.deposit(user.getBankAccount().getId(), amount);
            redirectAttrs.addFlashAttribute("success", "Dépôt de €" + amount + " effectué.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user/profile";
    }

    // ── Admin: all accounts ────────────────────────────────────────────────
    @GetMapping("/accounts")
    public String allAccounts(Model model) {
        model.addAttribute("accounts", bankAccountService.findAll());
        model.addAttribute("username", userSession.getUsername());
        model.addAttribute("isAdmin", userSession.isAdmin());
        return "account/list";
    }
}
