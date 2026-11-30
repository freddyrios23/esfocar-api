
package cl.duoc.esfocar_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

// Creo esta clase para representar los módulos de ESFOCAR.
@Entity
@Table(name = "modulos")
public class Modulo {

    // Genero un identificador único para cada módulo.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Guardo el nombre del módulo.
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    // Creo el constructor vacío que necesita JPA.
    public Modulo() {
    }

    // Creo los métodos para consultar y modificar los datos.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
