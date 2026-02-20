package com.mlv.cars.controller;

import com.mlv.cars.dto.RentalFormData;
import com.mlv.cars.model.Car;
import com.mlv.cars.model.Rental;
import com.mlv.cars.service.CarService;
import com.mlv.cars.service.RentalService;
import com.mlv.cars.service.UserService;
import com.mlv.cars.session.UserSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/rental")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final CarService carService;
    private final UserService userService;
    private final UserSession userSession;

    /*
     * RentalFormData is request-scoped: a fresh instance is injected
     * for each HTTP request — used for form validation and price computation.
     */
    private final RentalFormData rentalFormData;

    // ── My Rentals ─────────────────────────────────────────────────────────
    @GetMapping("/my")
    public String myRentals(Model model) {
        List<Rental> rentals = rentalService.findByUserId(userSession.getUserId());
        model.addAttribute("rentals", rentals);
        model.addAttribute("username", userSession.getUsername());
        return "rental/my-rentals";
    }

    // ── Rent a Car Form ────────────────────────────────────────────────────
    @GetMapping("/rent/{carId}")
    public String rentForm(@PathVariable Long carId, Model model) {
        Car car = carService.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable"));

        if (!car.getAvailableForRent()) {
            model.addAttribute("error", "Cette voiture n'est pas disponible à la location.");
            return "redirect:/car/list";
        }

        model.addAttribute("car", car);
        model.addAttribute("username", userSession.getUsername());
        return "rental/rent";
    }

    // ── Rental Summary (preview before confirmation) ───────────────────────
    @PostMapping("/summary")
    public String summary(
            @RequestParam Long carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rentalStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rentalEnd,
            @RequestParam(required = false) String userComment,
            Model model) {

        // Request-scoped bean used here for validation and price computation
        rentalFormData.setCarId(carId);
        rentalFormData.setRentalStart(rentalStart);
        rentalFormData.setRentalEnd(rentalEnd);
        rentalFormData.setUserComment(userComment);
        rentalFormData.validate();

        if (!rentalFormData.isValid()) {
            model.addAttribute("error", rentalFormData.getErrorMessage());
            Car car = carService.findById(carId).orElseThrow();
            model.addAttribute("car", car);
            model.addAttribute("username", userSession.getUsername());
            return "rental/rent";
        }

        Car car = carService.findById(carId).orElseThrow();
        rentalFormData.setComputedPrice(rentalService.computeRentalPrice(car, rentalStart, rentalEnd));

        model.addAttribute("car", car);
        model.addAttribute("rentalStart", rentalStart);
        model.addAttribute("rentalEnd", rentalEnd);
        model.addAttribute("userComment", userComment);
        model.addAttribute("rentalPrice", rentalFormData.getComputedPrice());
        model.addAttribute("username", userSession.getUsername());

        userService.findById(userSession.getUserId()).ifPresent(u -> {
            if (u.getBankAccount() != null) {
                model.addAttribute("balance", u.getBankAccount().getAmount());
            }
        });

        return "rental/summary";
    }

    // ── Confirm Rental ─────────────────────────────────────────────────────
    @PostMapping("/confirm")
    public String confirm(
            @RequestParam Long carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rentalStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rentalEnd,
            @RequestParam(required = false) String userComment,
            RedirectAttributes redirectAttrs) {
        try {
            Rental rental = rentalService.rentCar(
                    carId, userSession.getUserId(), rentalStart, rentalEnd, userComment);
            redirectAttrs.addFlashAttribute("success",
                    "Location confirmée ! Référence #" + rental.getId());
            return "redirect:/rental/my";
        } catch (IllegalStateException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/rental/rent/" + carId;
        }
    }

    // ── Buy a Car ──────────────────────────────────────────────────────────
    @GetMapping("/buy/{carId}")
    public String buyForm(@PathVariable Long carId, Model model) {
        Car car = carService.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable"));

        if (!car.getAvailableForSale()) {
            model.addAttribute("error", "Cette voiture n'est pas à vendre.");
            return "redirect:/car/list";
        }

        model.addAttribute("car", car);
        model.addAttribute("username", userSession.getUsername());
        userService.findById(userSession.getUserId()).ifPresent(u -> {
            if (u.getBankAccount() != null) {
                model.addAttribute("balance", u.getBankAccount().getAmount());
            }
        });
        return "rental/buy";
    }

    @PostMapping("/buy/confirm")
    public String buyConfirm(@RequestParam Long carId, RedirectAttributes redirectAttrs) {
        try {
            rentalService.buyCar(carId, userSession.getUserId());
            redirectAttrs.addFlashAttribute("success", "Achat effectué avec succès !");
            return "redirect:/rental/my";
        } catch (IllegalStateException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/rental/buy/" + carId;
        }
    }

    // ── Cancel Rental ──────────────────────────────────────────────────────
    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            rentalService.cancelRental(id, userSession.getUserId());
            redirectAttrs.addFlashAttribute("success", "Location annulée.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rental/my";
    }

    // ── Admin: all rentals ─────────────────────────────────────────────────
    @GetMapping("/all")
    public String allRentals(Model model) {
        model.addAttribute("rentals", rentalService.findAllRentals());
        model.addAttribute("purchases", rentalService.findAllPurchases());
        model.addAttribute("username", userSession.getUsername());
        return "rental/all-rentals";
    }
}
