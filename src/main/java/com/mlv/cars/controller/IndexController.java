package com.mlv.cars.controller;

import com.mlv.cars.session.UserSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final UserSession userSession;

    @GetMapping("/")
    public String index() {
        if (userSession.isAuthenticated()) {
            return "redirect:/car/list";
        }
        return "index";
    }
}
