package com.arbitros.contabilidad_arbitros.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity // Marca la clase como una entidad JPA
@Data   // Lombok: Genera métodos boilerplate
public class InformeArbitral {

    @Id // Este ID será la clave primaria y también la clave foránea al Partido.
    // No se usa @GeneratedValue porque el ID se obtendrá del Partido asociado.
    private Long id;

    private String rutaArchivo;    // La ruta donde se guardó físicamente el archivo del informe (ej. PDF)
    private String contenidoTexto; // Opcional: Un resumen o extracto del contenido del informe
    private Boolean aprobado;      // Indica si el informe ha sido revisado y aprobado (true/false)

    // Define una relación "Uno a Uno": Un InformeArbitral pertenece a UN Partido.
    // - @OneToOne: Indica la relación.
    // - @MapsId: Crucial. Le dice a JPA que el ID de este InformeArbitral se mapea al ID del Partido asociado.
    //   Esto significa que el ID de InformeArbitral será el mismo que el ID del Partido.
    // - @JoinColumn: Especifica la columna de clave foránea en la tabla 'informe_arbitral' que apunta a 'partidos'.
    //   - name="partido_id": El nombre de la columna en la tabla 'informe_arbitral'.
    @OneToOne
    @MapsId // Mapea la clave primaria de esta entidad a la clave primaria de la entidad asociada
    @JoinColumn(name = "partido_id") // La columna FK en esta tabla que apunta a la PK de Partido
    private Partido partido; // El partido al que pertenece este informe

    public InformeArbitral() {}

    public InformeArbitral(String rutaArchivo, String contenidoTexto, Partido partido) {
        this.rutaArchivo = rutaArchivo;
        this.contenidoTexto = contenidoTexto;
        this.aprobado = false; // Por defecto, el informe no está aprobado
        this.partido = partido;
        // El ID se asignará automáticamente cuando se persista con @MapsId
    }
}