package com.kurvalf.valvetrack.controller;

import com.kurvalf.valvetrack.model.User;
import com.kurvalf.valvetrack.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("newUser", new User());
        model.addAttribute("activeMenu", "admin");
        model.addAttribute("title", "Kullanıcı Yönetimi");
        return "admin/users";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user,
                          RedirectAttributes redirectAttributes) {
        try {
            userService.saveUser(user);
            redirectAttributes.addFlashAttribute("success",
                user.getFullName() + " kullanıcısı oluşturuldu.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Kullanıcı oluşturulamadı: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Kullanıcı silindi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Silinemedi: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
