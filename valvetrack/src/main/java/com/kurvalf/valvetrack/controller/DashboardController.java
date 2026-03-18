package com.kurvalf.valvetrack.controller;

import com.kurvalf.valvetrack.service.ValveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ValveService valveService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAllAttributes(valveService.getDashboardStats());
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("title", "Dashboard");
        return "dashboard";
    }
}
