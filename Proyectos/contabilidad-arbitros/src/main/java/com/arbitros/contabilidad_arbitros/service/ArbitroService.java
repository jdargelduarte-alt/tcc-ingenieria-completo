package com.arbitros.contabilidad_arbitros.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.arbitros.contabilidad_arbitros.model.Arbitro;
import com.arbitros.contabilidad_arbitros.model.Partido;
import com.arbitros.contabilidad_arbitros.repository.ArbitroRepository;

@Service // Marca esta clase como un componente de servicio de Spring
public class ArbitroService {

    private final ArbitroRepository arbitroRepository;
    private final PartidoService partidoService; // Necesitamos el PartidoService para calcular pagos

    // Inyección de dependencias: Spring automáticamente provee instancias de los repositorios y servicios.
   
    public ArbitroService(ArbitroRepository arbitroRepository, PartidoService partidoService) {
        this.arbitroRepository = arbitroRepository;
        this.partidoService = partidoService;
    }

    // --- Métodos CRUD básicos para Árbitros ---
    public List<Arbitro> getAllArbitros() {
        return arbitroRepository.findAll();
    }

    public Optional<Arbitro> getArbitroById(Long id) {
        return arbitroRepository.findById(id);
    }

    public Arbitro saveArbitro(Arbitro arbitro) {
        // Aquí se podría añadir lógica de validación adicional antes de guardar un nuevo árbitro
        return arbitroRepository.save(arbitro);
    }

    public Arbitro updateArbitro(Long id, Arbitro arbitroDetails) {
        return arbitroRepository.findById(id)
                .map(arbitro -> {
                    arbitro.setNombre(arbitroDetails.getNombre());
                    arbitro.setApellido(arbitroDetails.getApellido());
                    arbitro.setEmail(arbitroDetails.getEmail());
                    arbitro.setCategoria(arbitroDetails.getCategoria());
                    return arbitroRepository.save(arbitro);
                })
                .orElseThrow(() -> new RuntimeException("Árbitro no encontrado con ID: " + id));
    }

    public void deleteArbitro(Long id) {
        if (!arbitroRepository.existsById(id)) {
            throw new RuntimeException("Árbitro no encontrado con ID: " + id);
        }
        arbitroRepository.deleteById(id);
    }

    // --- Lógica de Negocio Específica: Cálculo de Pago Mensual ---
    public double calcularPagoMensual(Long arbitroId, int mes, int anio) {
        // 1. Obtener el árbitro para conocer su categoría
        Arbitro arbitro = arbitroRepository.findById(arbitroId)
                .orElseThrow(() -> new RuntimeException("Árbitro no encontrado con ID: " + arbitroId));

        // 2. Obtener los partidos dirigidos por este árbitro en el mes y año dados,
        //    y que sus informes hayan sido aprobados.
        List<Partido> partidosAprobados = partidoService.getPartidosByArbitroAndMonth(arbitroId, mes, anio)
                .stream()
                .filter(partido -> partido.getInforme() != null && partido.getInforme().getAprobado() != null && partido.getInforme().getAprobado())
                .toList(); // En Java 16+, se puede usar toList()

        // 3. Definir tarifas por categoría
        double tarifaPorPartido = switch (arbitro.getCategoria()) {
            case 1 -> 500.0; // Ejemplo de tarifa para categoría 1
            case 2 -> 300.0; // Ejemplo de tarifa para categoría 2
            case 3 -> 150.0; // Ejemplo de tarifa para categoría 3
            default -> 0.0; // Categoría desconocida
        };

        // 4. Calcular el pago total
        return partidosAprobados.size() * tarifaPorPartido;
    }
}