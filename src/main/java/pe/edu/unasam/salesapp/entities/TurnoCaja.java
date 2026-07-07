package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "turnos_caja")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurnoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turnos_caja")
    private Integer idTurnosCaja;

    @Column(name = "fecha_apertura", nullable = false)
    private LocalDateTime fechaApertura;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "monto_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoInicial;

    @Column(name = "monto_final", precision = 10, scale = 2)
    private BigDecimal montoFinal;

    @Column(name = "monto_final_sistema", precision = 10, scale = 2)
    private BigDecimal montoFinalSistema;

    @Column(name = "diferencia_arqueo", precision = 10, scale = 2)
    private BigDecimal diferenciaArqueo;

    // CORRECCIÓN 1: FK mapeada al objeto Colaborador
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_colaborador", nullable = false)
    private Colaborador colaborador;

    // CORRECCIÓN 2: FK mapeada al objeto Caja
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_caja", nullable = false)
    private Caja caja;

    // Para mantener sincronizado tu modelo
    @OneToMany(mappedBy = "turnoCaja", fetch = FetchType.LAZY)
    private List<Venta> ventasRealizadas;
}