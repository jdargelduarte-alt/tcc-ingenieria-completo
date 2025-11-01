package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.model.Partido;
import com.arbitros.contabilidad_arbitros.service.ArbitroService;
import com.arbitros.contabilidad_arbitros.service.PartidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/partidos")
public class PartidoWebController {

    private final PartidoService partidoService;
    private final ArbitroService arbitroService;

    public PartidoWebController(PartidoService partidoService, ArbitroService arbitroService) {
        this.partidoService = partidoService;
        this.arbitroService = arbitroService;
    }

    @GetMapping
    public String listarPartidos(Model model) {
        model.addAttribute("partidos", partidoService.getAllPartidos());
        model.addAttribute("arbitros", arbitroService.getAllArbitros());
        model.addAttribute("partido", new Partido());
        model.addAttribute("title", "Partidos");
        return "partidos/list";
    }

    @PostMapping("/save")
    public String guardarPartido(@RequestParam("arbitroId") Long arbitroId,
                                 @ModelAttribute Partido partido,
                                 @RequestParam("informeFile") MultipartFile informeFile,
                                 RedirectAttributes redirectAttributes) {
        try {
            Partido saved = partidoService.savePartidoConInforme(arbitroId, partido, informeFile);
            redirectAttributes.addFlashAttribute("successMessage", "Partido y informe guardados correctamente (ID: " + saved.getId() + ")");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al guardar el informe: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/partidos";
    }

    @GetMapping("/{id}/delete")
    public String eliminarPartido(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            partidoService.deletePartido(id);
            redirectAttributes.addFlashAttribute("successMessage", "Partido eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar el partido: " + e.getMessage());
        }
        return "redirect:/partidos";
    }
}
