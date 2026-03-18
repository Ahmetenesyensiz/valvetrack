package com.kurvalf.valvetrack.controller;

import com.kurvalf.valvetrack.model.*;
import com.kurvalf.valvetrack.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/valves")
@RequiredArgsConstructor
public class ValveController {

    private final ValveService valveService;
    private final QrCodeService qrCodeService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("valves", valveService.getAllValves());
        model.addAttribute("statuses", Valve.ValveStatus.values());
        model.addAttribute("types", Valve.ValveType.values());
        model.addAttribute("activeMenu", "valves");
        model.addAttribute("title", "Vana Envanteri");
        return "valves/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("valve", new Valve());
        model.addAttribute("types", Valve.ValveType.values());
        model.addAttribute("customers", valveService.getAllCustomers());
        model.addAttribute("facilities", valveService.getAllFacilities());
        model.addAttribute("activeMenu", "valves");
        model.addAttribute("title", "Yeni Vana");
        return "valves/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Valve valve = valveService.findById(id)
            .orElseThrow(() -> new RuntimeException("Vana bulunamadi"));
        model.addAttribute("valve", valve);
        model.addAttribute("types", Valve.ValveType.values());
        model.addAttribute("customers", valveService.getAllCustomers());
        model.addAttribute("facilities", valveService.getAllFacilities());
        model.addAttribute("activeMenu", "valves");
        model.addAttribute("title", "Vana Düzenle");
        return "valves/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Map<String, String> params,
                      RedirectAttributes redirectAttributes) {
        try {
            Valve valve = new Valve();
            if (params.get("id") != null && !params.get("id").isEmpty()) {
                Long id = Long.parseLong(params.get("id"));
                valve = valveService.findById(id).orElse(new Valve());
            }

            if (params.get("serialNo") != null && !params.get("serialNo").isBlank()) {
                valve.setSerialNo(params.get("serialNo"));
            }

            if (params.get("valveType") != null && !params.get("valveType").isBlank()) {
                valve.setValveType(Valve.ValveType.valueOf(params.get("valveType")));
            }

            if (params.get("status") != null && !params.get("status").isBlank()) {
                valve.setStatus(Valve.ValveStatus.valueOf(params.get("status")));
            }

            valve.setDn(emptyToNull(params.get("dn")));
            valve.setPn(emptyToNull(params.get("pn")));
            valve.setBodyMaterial(emptyToNull(params.get("bodyMaterial")));
            valve.setTrimMaterial(emptyToNull(params.get("trimMaterial")));
            valve.setSealMaterial(emptyToNull(params.get("sealMaterial")));
            valve.setApiStandard(emptyToNull(params.get("apiStandard")));
            valve.setCertificateNo(emptyToNull(params.get("certificateNo")));
            valve.setNotes(emptyToNull(params.get("notes")));

            if (params.get("testPressure") != null && !params.get("testPressure").isBlank()) {
                valve.setTestPressure(Double.parseDouble(params.get("testPressure")));
            }

            if (params.get("productionDate") != null && !params.get("productionDate").isBlank()) {
                valve.setProductionDate(java.time.LocalDate.parse(params.get("productionDate")));
            }

            if (params.get("testDate") != null && !params.get("testDate").isBlank()) {
                valve.setTestDate(java.time.LocalDate.parse(params.get("testDate")));
            }

            if (params.get("shipmentDate") != null && !params.get("shipmentDate").isBlank()) {
                valve.setShipmentDate(java.time.LocalDate.parse(params.get("shipmentDate")));
            }

            if (params.get("warrantyExpiry") != null && !params.get("warrantyExpiry").isBlank()) {
                valve.setWarrantyExpiry(java.time.LocalDate.parse(params.get("warrantyExpiry")));
            }

            String customerId = params.get("customer.id");
            if (customerId != null && !customerId.isBlank()) {
                valveService.findCustomerById(Long.parseLong(customerId)).ifPresent(valve::setCustomer);
            } else {
                valve.setCustomer(null);
            }

            String facilityId = params.get("facility.id");
            if (facilityId != null && !facilityId.isBlank()) {
                valveService.getAllFacilities().stream()
                    .filter(f -> f.getId().equals(Long.parseLong(facilityId)))
                    .findFirst()
                    .ifPresent(valve::setFacility);
            } else {
                valve.setFacility(null);
            }

            Valve saved = valveService.saveValve(valve);

            String qrPath = qrCodeService.generateAndSaveQrCode(saved.getId(), saved.getSerialNo());
            saved.setQrCodePath(qrPath);
            valveService.saveValve(saved);

            redirectAttributes.addFlashAttribute("success",
                "Vana kaydedildi: " + saved.getSerialNo());
            return "redirect:/valves/" + saved.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Hata: " + e.getMessage());
            return "redirect:/valves/new";
        }
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        try {
            Valve valve = valveService.findById(id)
                .orElseThrow(() -> new RuntimeException("Vana bulunamadi: " + id));
            
            List<MaintenanceLog> logs = valveService.getLogsByValve(id);
            
            model.addAttribute("valve", valve);
            model.addAttribute("logs", logs);
            model.addAttribute("logTypes", MaintenanceLog.LogType.values());
            model.addAttribute("logStatuses", MaintenanceLog.LogStatus.values());
            model.addAttribute("newLog", new MaintenanceLog());
            model.addAttribute("activeMenu", "valves");
            model.addAttribute("title", "Vana Detayı - " + valve.getSerialNo());
            return "valves/detail";
        } catch (Exception e) {
            return "redirect:/valves";
        }
    }

    @GetMapping("/serial/{serialNo}")
    public String detailBySerial(@PathVariable String serialNo, Model model) {
        Valve valve = valveService.findBySerialNo(serialNo)
            .orElseThrow(() -> new RuntimeException("Vana bulunamadi: " + serialNo));
        return "redirect:/valves/" + valve.getId();
    }

    @PostMapping("/{id}/log")
    public String addLog(@PathVariable Long id,
                        @RequestParam String logType,
                        @RequestParam String status,
                        @RequestParam(required = false) String technicianName,
                        @RequestParam(required = false) String logDate,
                        @RequestParam(required = false) String nextMaintenanceDate,
                        @RequestParam(required = false) String description,
                        @RequestParam(required = false) String partsReplaced,
                        @RequestParam(required = false) List<MultipartFile> photos,
                        RedirectAttributes redirectAttributes,
                        Principal principal) {
        try {
            Valve valve = valveService.findById(id)
                .orElseThrow(() -> new RuntimeException("Vana bulunamadı"));

            MaintenanceLog log = new MaintenanceLog();
            log.setValve(valve);
            log.setLogType(MaintenanceLog.LogType.valueOf(logType));
            log.setStatus(MaintenanceLog.LogStatus.valueOf(status));
            log.setTechnicianName(technicianName);
            log.setDescription(description);
            log.setPartsReplaced(partsReplaced);
            log.setCreatedBy(principal != null ? principal.getName() : "system");

            if (logDate != null && !logDate.isBlank()) {
                log.setLogDate(java.time.LocalDate.parse(logDate));
            } else {
                log.setLogDate(java.time.LocalDate.now());
            }

            if (nextMaintenanceDate != null && !nextMaintenanceDate.isBlank()) {
                log.setNextMaintenanceDate(java.time.LocalDate.parse(nextMaintenanceDate));
            }

            valveService.saveLog(log, photos);
            redirectAttributes.addFlashAttribute("success", "Bakım kaydı eklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Hata: " + e.getMessage());
        }
        return "redirect:/valves/" + id;
    }

    @GetMapping("/{id}/qr")
    public ResponseEntity<byte[]> getQrCode(@PathVariable Long id) throws Exception {
        Valve valve = valveService.findById(id)
            .orElseThrow(() -> new RuntimeException("Vana bulunamadi"));
        String url = "http://localhost:8080/valves/" + id;
        byte[] qrBytes = qrCodeService.generateQrCodeBytes(url);
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(qrBytes);
    }

                    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        valveService.deleteValve(id);
        redirectAttributes.addFlashAttribute("success", "Vana silindi.");
        return "redirect:/valves";
    }

    // Log detay sayfası
    @GetMapping("/logs/{id}")
    public String logDetail(@PathVariable Long id, Model model) {
        try {
            MaintenanceLog log = valveService.findLogById(id)
                .orElseThrow(() -> new RuntimeException("Kayıt bulunamadı"));
            
            // Photos'u hem entity'den hem repository'den al
            List<LogPhoto> photos = valveService.getPhotosByLog(id);
            
            model.addAttribute("log", log);
            model.addAttribute("photos", photos);
            model.addAttribute("activeMenu", "valves");
            model.addAttribute("title", "Bakım Kaydı");
            return "valves/log-detail";
        } catch (Exception e) {
            return "redirect:/valves";
        }
    }

    // Sonradan fotoğraf ekleme
    @PostMapping("/logs/{id}/photos")
    public String addPhotos(@PathVariable Long id,
                           @RequestParam List<MultipartFile> photos,
                           RedirectAttributes redirectAttributes) {
        try {
            valveService.addPhotosToLog(id, photos);
            redirectAttributes.addFlashAttribute("success", "Fotoğraflar eklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Hata: " + e.getMessage());
        }
        return "redirect:/valves/logs/" + id;
    }
}
