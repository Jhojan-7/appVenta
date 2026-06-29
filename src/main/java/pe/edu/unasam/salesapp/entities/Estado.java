package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "estado_producto")
public class Estado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_producto")
    private Integer idEstadoProducto;

    @Column(name = "estado", nullable = false, length = 45)
    private String estado;

    @Transient
    private Long totalProductos;
}