package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.*; // Importamos todo de lombok para mayor comodidad
import java.time.LocalDate;

@Entity
@Table(name = "asignaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Asignaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Integer idAsignacion;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @ToString.Exclude // <--- VITAL: Evita el bucle infinito al imprimir
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_colaborador", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_cargo", nullable = false)
    private Cargos cargo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_estado_asignacion", nullable = false)
    private EstadosAsignacion estado;
}