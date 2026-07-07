package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_caja")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovimientoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento_caja")
    private Integer idMovimientoCaja;

    @Column(name = "tipo_movimiento", nullable = false, length = 45) // "INGRESO" o "EGRESO"
    private String tipoMovimiento;

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "motivo_descripcion", nullable = false, columnDefinition = "TEXT")
    private String motivoDescripcion;

    // CORRECCIÓN: FK mapeada al objeto TurnoCaja completo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_turnos_caja", nullable = false)
    private TurnoCaja turnoCaja;
}