package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.model.Partido;
import com.arbitros.contabilidad_arbitros.service.PartidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/partidos")
public class PartidoController {

    private final PartidoService partidoService;

    
    public PartidoController(PartidoService partidoService) {
        this.partidoService = partidoService;
    }

    // GET /api/partidos: Obtener todos los partidos
    @GetMapping
    public ResponseEntity<List<Partido>> getAllPartidos() {
        List<Partido> partidos = partidoService.getAllPartidos();
        return new ResponseEntity<>(partidos, HttpStatus.OK);
    }

    // GET /api/partidos/{id}: Obtener un partido por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Partido> getPartidoById(@PathVariable Long id) {
        return partidoService.getPartidoById(id)
                .map(partido -> new ResponseEntity<>(partido, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/partidos (para subir un partido con su informe adjunto)
    // Consume: multipart/form-data porque estamos enviando un archivo
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<Partido> uploadPartidoWithInforme(
            @RequestParam("arbitroId") Long arbitroId,           // ID del árbitro
            @RequestParam("nombrePartido") String nombrePartido, // Nombre del partido
            @RequestParam("fecha") String fechaStr,              // Fecha como String (ej: "2023-10-26")
            @RequestParam("informe") MultipartFile informeFile) { // El archivo del informe

        try {
            Partido nuevoPartido = new Partido();
            nuevoPartido.setNombrePartido(nombrePartido);
            nuevoPartido.setFecha(LocalDate.parse(fechaStr)); // Convertir el String de fecha a LocalDate

            Partido savedPartido = partidoService.savePartidoConInforme(arbitroId, nuevoPartido, informeFile);
            return new ResponseEntity<>(savedPartido, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Errores de validación como informe vacío
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IOException e) {
            // Errores al guardar el archivo en el sistema de archivos
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al guardar el informe: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            // Errores como árbitro no encontrado
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // DELETE /api/partidos/{id}: Eliminar un partido
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletePartido(@PathVariable Long id) {
        try {
            partidoService.deletePartido(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    // GET /api/partidos/arbitro/{arbitroId}/mes?mes=X&anio=Y: Obtener partidos de un árbitro en un mes específico
    @GetMapping("/arbitro/{arbitroId}/mes")
    public ResponseEntity<List<Partido>> getPartidosByArbitroAndMonth(
            @PathVariable Long arbitroId,
            @RequestParam int mes,
            @RequestParam int anio) {
        List<Partido> partidos = partidoService.getPartidosByArbitroAndMonth(arbitroId, mes, anio);
        return new ResponseEntity<>(partidos, HttpStatus.OK);
    }

    // POST /api/partidos/{partidoId}/aprobarInforme?aprobado=true: Marcar un informe como aprobado/no aprobado
    @PostMapping("/{partidoId}/aprobarInforme")
    public ResponseEntity<String> aprobarInforme(@PathVariable Long partidoId, @RequestParam boolean aprobado) {
        return partidoService.aprobarInforme(partidoId, aprobado)
                .map(informe -> new ResponseEntity<>("Informe del partido " + partidoId + " marcado como " + (aprobado ? "aprobado" : "no aprobado"), HttpStatus.OK))
                .orElse(new ResponseEntity<>("Informe no encontrado para el partido " + partidoId, HttpStatus.NOT_FOUND));
    }
}