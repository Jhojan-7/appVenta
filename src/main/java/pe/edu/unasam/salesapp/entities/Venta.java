package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "ventas") // Mapea con la tabla 'ventas'
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta") //
    private Integer idVenta;

    @Column(name = "fecha", nullable = false, updatable = false) //
    private LocalDateTime fecha;

    @Column(name = "sub_total", nullable = false, precision = 10, scale = 2) //
    private BigDecimal subTotal;

    @Column(name = "igv_total", nullable = false, precision = 10, scale = 2) //
    private BigDecimal igvTotal;

    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2) //
    private BigDecimal montoTotal;

    @Column(name = "monto_recibido", nullable = false, precision = 10, scale = 2) //
    private BigDecimal montoRecibido;

    @Column(name = "vuelto", nullable = false, precision = 10, scale = 2) //
    private BigDecimal vuelto;

    // --- RELACIONES CORREGIDAS CON LAS COLUMNAS DE LA CAPTURA ---

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_tipo_comprobante", nullable = false) //
    private TipoComprobante tipoComprobante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_metodo_pago", nullable = false) //
    private MetodoPago metodoPago;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_cliente", nullable = true) //
    private Clientes cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_turnos_caja", nullable = false) //
    private TurnoCaja turnoCaja;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles;

    @PrePersist
    protected void onCreate() {
        this.fecha = LocalDateTime.now(); // Asigna la fecha automática del sistema antes de guardar
    }

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL)
    private List<DetalleVenta> detalleVentas;
}