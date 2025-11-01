package com.arbitros.contabilidad_arbitros.controller;

import com.arbitros.contabilidad_arbitros.model.Arbitro;
import com.arbitros.contabilidad_arbitros.service.ArbitroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController // Indica que esta clase es un controlador REST y los métodos devuelven datos directamente (JSON/XML)
@RequestMapping("/api/arbitros") // Define la URL base para todos los endpoints de este controlador
public class ArbitroController {

    private final ArbitroService arbitroService;

    // Inyección de dependencias: Spring provee la instancia de ArbitroService
    public ArbitroController(ArbitroService arbitroService) {
        this.arbitroService = arbitroService;
    }

    // GET /api/arbitros: Obtener todos los árbitros
    @GetMapping
    public ResponseEntity<List<Arbitro>> getAllArbitros() {
        List<Arbitro> arbitros = arbitroService.getAllArbitros();
        return new ResponseEntity<>(arbitros, HttpStatus.OK); // Código 200 OK
    }

    // GET /api/arbitros/{id}: Obtener un árbitro por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Arbitro> getArbitroById(@PathVariable Long id) {
        return arbitroService.getArbitroById(id)
                .map(arbitro -> new ResponseEntity<>(arbitro, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND)); // Código 404 Not Found si no se encuentra
    }

    // POST /api/arbitros: Crear un nuevo árbitro
    @PostMapping
    public ResponseEntity<Arbitro> createArbitro(@RequestBody Arbitro arbitro) {
        try {
            Arbitro newArbitro = arbitroService.saveArbitro(arbitro);
            return new ResponseEntity<>(newArbitro, HttpStatus.CREATED); // Código 201 Created
        } catch (Exception e) {
            // Manejar errores de validación o duplicados, por ejemplo si el email ya existe
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error al crear el árbitro: " + e.getMessage());
        }
    }

    // PUT /api/arbitros/{id}: Actualizar un árbitro existente
    @PutMapping("/{id}")
    public ResponseEntity<Arbitro> updateArbitro(@PathVariable Long id, @RequestBody Arbitro arbitroDetails) {
        try {
            Arbitro updatedArbitro = arbitroService.updateArbitro(id, arbitroDetails);
            return new ResponseEntity<>(updatedArbitro, HttpStatus.OK); // Código 200 OK
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); // Código 404 Not Found
        }
    }

    // DELETE /api/arbitros/{id}: Eliminar un árbitro
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteArbitro(@PathVariable Long id) {
        try {
            arbitroService.deleteArbitro(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // Código 204 No Content (eliminación exitosa sin cuerpo de respuesta)
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); // Código 404 Not Found
        }
    }

    // GET /api/arbitros/{id}/pagoMensual?mes=X&anio=Y: Calcular el pago mensual de un árbitro
    @GetMapping("/{id}/pagoMensual")
    public ResponseEntity<Double> getPagoMensual(@PathVariable Long id,
                                                 @RequestParam int mes,
                                                 @RequestParam int anio) {
        try {
            double pago = arbitroService.calcularPagoMensual(id, mes, anio);
            return new ResponseEntity<>(pago, HttpStatus.OK);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); // Árbitro no encontrado
        }
    }
}