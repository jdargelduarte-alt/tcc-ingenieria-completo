package com.arbitros.contabilidad_arbitros.model;
import jakarta.persistence.*; // Importa las anotaciones de JPA para Spring Boot 3+
import lombok.Data;          // Importa la anotación @Data de Lombok
import java.util.List;        // Para la lista de partidos dirigidos

@Entity // Indica que esta clase es una entidad JPA y se mapeará a una tabla en la DB
@Data   // Anotación de Lombok: Genera getters, setters, toString, equals y hashCode automáticamente
public class Arbitro {

    
    @Id // Marca este campo como la clave primaria de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Configura la generación automática del ID (auto-incremento en MySQL)
    private Long id; // Tipo Long para el ID, que es un entero grande

    private String nombre;
    private String apellido;

    @Column(unique = true) // Asegura que el email sea único en la base de datos
    private String email;

    private Integer categoria; // Categoría del árbitro (1, 2 o 3). Integer permite null, pero en este caso siempre debería tener valor.

    // Define una relación "Uno a Muchos": Un Arbitro puede dirigir muchos Partidos.
    // - mappedBy="arbitro": Indica que el campo 'arbitro' en la clase Partido es el dueño de la relación.
    // - cascade=CascadeType.ALL: Operaciones en Arbitro (ej. eliminar) se propagan a los Partidos relacionados.
    // - orphanRemoval=true: Si un Partido se quita de esta lista, se elimina de la DB.
    @OneToMany(mappedBy = "arbitro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Partido> partidosDirigidos; // Lista de partidos que este árbitro ha dirigido

    // Constructor sin argumentos: Requerido por JPA (Hibernate) para crear instancias al cargar de la DB.
    public Arbitro() {}

    // Constructor con argumentos: Útil para crear objetos Arbitro más fácilmente en el código.
    public Arbitro(String nombre, String apellido, String email, Integer categoria) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.categoria = categoria;
    }
}
