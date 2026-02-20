package com.mlv.cars.controller;

import com.mlv.cars.dto.CarDto;
import com.mlv.cars.model.Car;
import com.mlv.cars.model.CarType;
import com.mlv.cars.service.CarService;
import com.mlv.cars.session.UserSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/car")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;
    private final UserSession userSession;

    /*
     * ObjectProvider<CarDto> is used because CarDto is prototype-scoped.
     * Each call to carDtoProvider.getObject() returns a brand-new instance.
     */
    private final ObjectProvider<CarDto> carDtoProvider;

    // ── List ───────────────────────────────────────────────────────────────
    @GetMapping("/list")
    public String list(Model model) {
        List<Car> cars = carService.findAll();
        model.addAttribute("cars", cars);
        model.addAttribute("username", userSession.getUsername());
        model.addAttribute("isAdmin", userSession.isAdmin());
        return "car/list";
    }

    // ── View ──────────────────────────────────────────────────────────────
    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Car car = carService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable : " + id));
        model.addAttribute("car", car);
        model.addAttribute("username", userSession.getUsername());
        model.addAttribute("isAdmin", userSession.isAdmin());
        return "car/view";
    }

    // ── Create ────────────────────────────────────────────────────────────
    @GetMapping("/create")
    public String createForm(Model model) {
        // Prototype: fresh CarDto for each form
        model.addAttribute("carDto", carDtoProvider.getObject());
        model.addAttribute("carTypes", CarType.values());
        model.addAttribute("username", userSession.getUsername());
        return "car/create";
    }

    @PostMapping("/create")
    public String createSubmit(@Valid @ModelAttribute("carDto") CarDto carDto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            model.addAttribute("carTypes", CarType.values());
            model.addAttribute("username", userSession.getUsername());
            return "car/create";
        }
        Car car = carService.createFromDto(carDto);
        redirectAttrs.addFlashAttribute("success", "Voiture '" + car.getDisplayName() + "' créée avec succès.");
        return "redirect:/car/list";
    }

    // ── Edit ──────────────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Car car = carService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable : " + id));
        CarDto dto = carService.toDto(car);
        model.addAttribute("carDto", dto);
        model.addAttribute("carId", id);
        model.addAttribute("carTypes", CarType.values());
        model.addAttribute("username", userSession.getUsername());
        return "car/edit";
    }

    @PostMapping("/edit/{id}")
    public String editSubmit(@PathVariable Long id,
                             @Valid @ModelAttribute("carDto") CarDto carDto,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            model.addAttribute("carId", id);
            model.addAttribute("carTypes", CarType.values());
            model.addAttribute("username", userSession.getUsername());
            return "car/edit";
        }
        Car car = carService.updateFromDto(id, carDto);
        redirectAttrs.addFlashAttribute("success", "Voiture '" + car.getDisplayName() + "' mise à jour.");
        return "redirect:/car/list";
    }

    // ── Delete ────────────────────────────────────────────────────────────
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        carService.deleteById(id);
        redirectAttrs.addFlashAttribute("success", "Voiture supprimée.");
        return "redirect:/car/list";
    }
}
