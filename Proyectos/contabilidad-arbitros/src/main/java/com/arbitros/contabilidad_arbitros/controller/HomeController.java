package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.repository.InformeArbitralRepository;
import com.arbitros.contabilidad_arbitros.service.ArbitroService;
import com.arbitros.contabilidad_arbitros.service.PartidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ArbitroService arbitroService;
    private final PartidoService partidoService;
    private final InformeArbitralRepository informeArbitralRepository;

    public HomeController(ArbitroService arbitroService,
                          PartidoService partidoService,
                          InformeArbitralRepository informeArbitralRepository) {
        this.arbitroService = arbitroService;
        this.partidoService = partidoService;
        this.informeArbitralRepository = informeArbitralRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Inicio");
        // contadores para la página principal
        model.addAttribute("totalArbitros", arbitroService.getAllArbitros().size());
        model.addAttribute("totalPartidos", partidoService.getAllPartidos().size());
        model.addAttribute("totalInformes", informeArbitralRepository.count());
        return "index";
    }
}