package com.arbitros.contabilidad_arbitros.service;

import com.arbitros.contabilidad_arbitros.model.Arbitro;
import com.arbitros.contabilidad_arbitros.model.InformeArbitral;
import com.arbitros.contabilidad_arbitros.model.Partido;
import com.arbitros.contabilidad_arbitros.repository.ArbitroRepository;
import com.arbitros.contabilidad_arbitros.repository.InformeArbitralRepository;
import com.arbitros.contabilidad_arbitros.repository.PartidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile; // Para manejar la subida de archivos

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID; // Para generar nombres de archivo únicos

@Service // Marca esta clase como un componente de servicio de Spring
public class PartidoService {

    private final PartidoRepository partidoRepository;
    private final ArbitroRepository arbitroRepository;
    private final InformeArbitralRepository informeArbitralRepository;

    // --- Directorio donde se guardarán los archivos de los informes ---
    // ¡IMPORTANTE! Esta carpeta se creará en la raíz de tu proyecto (ej: 'contabilidad-arbitros/uploads/informes_arbitrales/')
    private final String UPLOAD_DIR = "uploads/informes_arbitrales/";

    
    public PartidoService(PartidoRepository partidoRepository,
                          ArbitroRepository arbitroRepository,
                          InformeArbitralRepository informeArbitralRepository) {
        this.partidoRepository = partidoRepository;
        this.arbitroRepository = arbitroRepository;
        this.informeArbitralRepository = informeArbitralRepository;

        // Asegurarse de que el directorio de subidas exista al iniciar el servicio
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath); // Intenta crear la carpeta si no existe
                System.out.println("Directorio de carga creado: " + uploadPath.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Error al crear el directorio de subida de informes: " + e.getMessage());
                // Considera lanzar una excepción para detener la aplicación si es crítico
            }
        }
    }

    // --- Métodos CRUD básicos para Partidos ---
    public List<Partido> getAllPartidos() {
        return partidoRepository.findAll();
    }

    public Optional<Partido> getPartidoById(Long id) {
        return partidoRepository.findById(id);
    }

    // --- Lógica de Negocio Específica: Guardar Partido con Informe ---
    public Partido savePartidoConInforme(Long arbitroId, Partido partido, MultipartFile file) throws IOException {
        // 1. Verificar si el árbitro existe
        Arbitro arbitro = arbitroRepository.findById(arbitroId)
                .orElseThrow(() -> new RuntimeException("Árbitro no encontrado con ID: " + arbitroId));

        partido.setArbitro(arbitro); // Asociar el partido al árbitro encontrado

        // 2. Validar y Guardar el archivo del informe
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El informe arbitral no puede estar vacío.");
        }

        String originalFileName = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        // Generar un nombre de archivo único para evitar colisiones
        String newFileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = Paths.get(UPLOAD_DIR, newFileName);
        Files.copy(file.getInputStream(), filePath); // Guardar el archivo en el sistema de archivos local

        // 3. Crear el InformeArbitral
        InformeArbitral informe = new InformeArbitral();
        informe.setRutaArchivo(filePath.toString()); // Guardar la ruta del archivo en el informe
        informe.setAprobado(false); // Por defecto, el informe no está aprobado y debe ser revisado

        // 4. Guardar el Partido y asociar el Informe
        // Primero guardamos el partido para que obtenga un ID
        Partido savedPartido = partidoRepository.save(partido);

        // Asociar el partido guardado al informe y establecer el mismo ID
        informe.setPartido(savedPartido);
        informe.setId(savedPartido.getId()); // @MapsId hará que el ID del informe sea el mismo que el del partido

        // Guardar el informe
        informeArbitralRepository.save(informe);

        // Asegurar que el partido también tenga la referencia al informe
        savedPartido.setInforme(informe);
        return savedPartido; // Retornar el partido con el informe ya asociado
    }

    public void deletePartido(Long id) {
        if (!partidoRepository.existsById(id)) {
            throw new RuntimeException("Partido no encontrado con ID: " + id);
        }
        partidoRepository.deleteById(id);
    }

    // --- Otros métodos de lógica de negocio para Partidos ---
    public List<Partido> getPartidosByArbitroAndMonth(Long arbitroId, int month, int year) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth()); // Último día del mes
        return partidoRepository.findByArbitroIdAndFechaBetween(arbitroId, startDate, endDate);
    }

    public Optional<InformeArbitral> aprobarInforme(Long partidoId, boolean aprobado) {
        Optional<InformeArbitral> optionalInforme = informeArbitralRepository.findById(partidoId);
        if (optionalInforme.isPresent()) {
            InformeArbitral informe = optionalInforme.get();
            informe.setAprobado(aprobado); // Establecer el estado de aprobación
            return Optional.of(informeArbitralRepository.save(informe));
        }
        return Optional.empty(); // Informe no encontrado
    }
}