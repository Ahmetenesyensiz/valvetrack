package com.kurvalf.valvetrack.controller;

import com.kurvalf.valvetrack.service.ValveService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final ValveService valveService;

    @GetMapping("/customers/{id}/facilities")
    public List<Map<String, Object>> getFacilities(@PathVariable Long id) {
        return valveService.getFacilitiesByCustomer(id).stream()
            .map(f -> Map.<String, Object>of(
                "id", f.getId(),
                "name", f.getName()
            ))
            .collect(Collectors.toList());
    }
}
