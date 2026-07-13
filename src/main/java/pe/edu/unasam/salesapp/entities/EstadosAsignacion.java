package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_asignaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadosAsignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_asignacion")
    private Integer idEstadoAsignacion;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado;
}