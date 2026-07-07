package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_caja")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EstadoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_caja", nullable = false)
    private Integer idEstadoCaja;

    @Column(name = "estado", nullable = false, length = 45) // Ej: "ABIERTO", "CERRADO", "MANTENIMIENTO"
    private String estado;
}