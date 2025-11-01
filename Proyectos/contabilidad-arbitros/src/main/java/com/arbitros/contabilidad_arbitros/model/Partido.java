package com.arbitros.contabilidad_arbitros.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate; // Para manejar fechas sin información de tiempo

@Entity // Marca la clase como una entidad JPA
@Data   // Lombok: Genera métodos boilerplate
public class Partido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombrePartido; // Ej: "Semifinal Copa XYZ"
    private LocalDate fecha;      // Fecha en que se dirigió el partido

    // Define una relación "Muchos a Uno": Muchos Partidos pueden ser dirigidos por UN Arbitro.
    // - @JoinColumn: Especifica la columna de clave foránea en la tabla 'partidos' que apunta a 'arbitros'.
    //   - name="arbitro_id": El nombre de la columna en la tabla 'partidos'.
    //   - nullable=false: Cada partido DEBE tener un árbitro asociado.
    @ManyToOne
    @JoinColumn(name = "arbitro_id", nullable = false)
    private Arbitro arbitro; // El árbitro que dirigió este partido

    // Define una relación "Uno a Uno": Un Partido tiene UN InformeArbitral.
    // - mappedBy="partido": Indica que el campo 'partido' en la clase InformeArbitral es el dueño de la relación.
    // - cascade=CascadeType.ALL: Operaciones en Partido se propagan al Informe relacionado.
    // - orphanRemoval=true: Si un Informe se quita de aquí, se elimina de la DB.
    // - @PrimaryKeyJoinColumn: El ID del InformeArbitral será el mismo ID del Partido.
    @OneToOne(mappedBy = "partido", cascade = CascadeType.ALL, orphanRemoval = true)
    @PrimaryKeyJoinColumn
    private InformeArbitral informe; // El informe arbitral asociado a este partido

    public Partido() {}

    public Partido(String nombrePartido, LocalDate fecha, Arbitro arbitro) {
        this.nombrePartido = nombrePartido;
        this.fecha = fecha;
        this.arbitro = arbitro;
    }
}