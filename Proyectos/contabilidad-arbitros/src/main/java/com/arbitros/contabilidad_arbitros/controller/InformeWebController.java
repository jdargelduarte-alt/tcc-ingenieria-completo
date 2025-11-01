package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.model.InformeArbitral;
import com.arbitros.contabilidad_arbitros.service.PartidoService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/informes")
public class InformeWebController {

    private final PartidoService partidoService;
   
    public InformeWebController(PartidoService partidoService) {
        this.partidoService = partidoService;
    }

    @GetMapping
    public String listarInformes(Model model) {
        List<InformeArbitral> informes = partidoService.getAllPartidos()
                .stream()
                .map(p -> p.getInforme())
                .filter(i -> i != null)
                .toList();
        model.addAttribute("informes", informes);
        model.addAttribute("title", "Informes");
        return "informes/list";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadInforme(@PathVariable Long id) {
        Optional<InformeArbitral> opt = partidoService.getPartidoById(id).map(p -> p.getInforme());
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        InformeArbitral informe = opt.get();
        Path file = Paths.get(informe.getRutaArchivo());
        try {
            Resource resource = new UrlResource(file.toUri());
            String filename = file.getFileName().toString();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{id}/aprobar")
    public String aprobarInforme(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            partidoService.aprobarInforme(id, true);
            redirectAttributes.addFlashAttribute("successMessage", "Informe aprobado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "No se pudo aprobar: " + e.getMessage());
        }
        return "redirect:/informes";
    }

    @PostMapping("/{id}/rechazar")
    public String rechazarInforme(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            partidoService.aprobarInforme(id, false);
            redirectAttributes.addFlashAttribute("successMessage", "Informe marcado como no aprobado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "No se pudo cambiar el estado: " + e.getMessage());
        }
        return "redirect:/informes";
    }
}