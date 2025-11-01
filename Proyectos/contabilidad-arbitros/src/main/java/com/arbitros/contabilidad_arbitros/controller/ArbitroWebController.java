package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.model.Arbitro;
import com.arbitros.contabilidad_arbitros.service.ArbitroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/arbitros")
public class ArbitroWebController {

    private final ArbitroService arbitroService;

    public ArbitroWebController(ArbitroService arbitroService) {
        this.arbitroService = arbitroService;
    }

    @GetMapping
    public String listarArbitros(Model model) {
        model.addAttribute("arbitros", arbitroService.getAllArbitros());
        model.addAttribute("arbitro", new Arbitro()); // Para el formulario de nuevo árbitro
        model.addAttribute("title", "Gestión de Árbitros");
        return "arbitros/list";
    }

    @PostMapping("/save")
    public String guardarArbitro(@Valid @ModelAttribute Arbitro arbitro, 
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "arbitros/list";
        }

        try {
            arbitroService.saveArbitro(arbitro);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Árbitro guardado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error al guardar el árbitro: " + e.getMessage());
        }

        return "redirect:/arbitros";
    }

    @GetMapping("/{id}/edit")
    public String editarArbitro(@PathVariable Long id, Model model) {
        arbitroService.getArbitroById(id).ifPresent(arbitro -> {
            model.addAttribute("arbitro", arbitro);
        });
        return "arbitros/list";
    }

    @GetMapping("/{id}/delete")
    public String eliminarArbitro(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            arbitroService.deleteArbitro(id);
            redirectAttributes.addFlashAttribute("successMessage", "Árbitro eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error al eliminar el árbitro: " + e.getMessage());
        }
        return "redirect:/arbitros";
    }
}