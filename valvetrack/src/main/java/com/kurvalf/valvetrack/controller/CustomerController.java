package com.kurvalf.valvetrack.controller;

import com.kurvalf.valvetrack.model.Customer;
import com.kurvalf.valvetrack.model.Facility;
import com.kurvalf.valvetrack.service.ValveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.ArrayList;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final ValveService valveService;

    @GetMapping
    public String list(Model model) {
        List<Customer> customers = valveService.getAllCustomers();
        model.addAttribute("customers", customers);
        model.addAttribute("activeMenu", "customers");
        model.addAttribute("title", "Müşteriler");
        return "customers/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("activeMenu", "customers");
        model.addAttribute("title", "Yeni Müşteri");
        return "customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Customer customer = valveService.findCustomerById(id)
            .orElseThrow(() -> new RuntimeException("Müşteri bulunamadı"));
        model.addAttribute("customer", customer);
        model.addAttribute("activeMenu", "customers");
        model.addAttribute("title", "Müşteri Düzenle");
        return "customers/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Customer customer,
                       RedirectAttributes redirectAttributes) {
        try {
            customer.setActive(true);
            valveService.saveCustomer(customer);
            redirectAttributes.addFlashAttribute("success", "Müşteri kaydedildi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Hata: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        try {
            Customer customer = valveService.findCustomerById(id)
                .orElseThrow(() -> new RuntimeException("Müşteri bulunamadı: " + id));

            List<Facility> facilities;
            try {
                facilities = valveService.getFacilitiesByCustomer(id);
            } catch (Exception e) {
                facilities = new ArrayList<>();
            }

            model.addAttribute("customer", customer);
            model.addAttribute("facilities", facilities);
            model.addAttribute("activeMenu", "customers");
            model.addAttribute("title", customer.getName());
            return "customers/detail";
        } catch (Exception e) {
            return "redirect:/customers";
        }
    }

    @PostMapping("/{id}/facility")
    public String addFacility(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam(required = false) String location,
                              RedirectAttributes redirectAttributes) {
        try {
            Customer customer = valveService.findCustomerById(id)
                .orElseThrow(() -> new RuntimeException("Müşteri bulunamadı"));
            Facility facility = new Facility();
            facility.setName(name);
            facility.setLocation(location);
            facility.setCustomer(customer);
            valveService.saveFacility(facility);
            redirectAttributes.addFlashAttribute("success", "Tesis eklendi: " + name);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Hata: " + e.getMessage());
        }
        return "redirect:/customers/" + id;
    }
}