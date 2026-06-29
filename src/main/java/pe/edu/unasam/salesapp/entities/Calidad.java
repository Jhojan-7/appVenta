package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "calidad_productos")
public class Calidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_calidad_producto")
    private Integer idCalidadProducto;

    @Column(name = "descripcion", nullable = false, length = 60)
    private String descripcion;

    // Constructor vacío (recomendado)
    public Calidad() {
    }

    // Constructor con parámetros principales
    public Calidad(String descripcion) {
        this.descripcion = descripcion;
    }
}