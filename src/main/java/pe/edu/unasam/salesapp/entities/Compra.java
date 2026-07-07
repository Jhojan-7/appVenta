package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "compras")
@ToString(exclude = {"proveedor", "detalles"}) // Evita bucles infinitos
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_compra")
    private Integer idCompra;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "sub_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal = BigDecimal.ZERO;

    @Column(name = "igv", nullable = false, precision = 10, scale = 2)
    private BigDecimal igv = BigDecimal.ZERO;

    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_proveedor", nullable = false)
    private Proveedor proveedor;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompra> detalles = new ArrayList<>();

    // ==================== MÉTODOS DE AYUDA ====================

    /**
     * Método útil para agregar un detalle manteniendo la relación bidireccional
     */
    public void agregarDetalle(DetalleCompra detalle) {
        detalles.add(detalle);
        detalle.setCompra(this);
    }

    /**
     * Método para recalcular totales (útil en Service)
     */
    public void recalcularTotales() {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetalleCompra det : detalles) {
            if (det.getTotal() != null) {
                subtotal = subtotal.add(det.getTotal());
            }
        }

        this.subTotal = subtotal;
        this.igv = subtotal.multiply(BigDecimal.valueOf(0.18));
        this.montoTotal = subtotal.add(this.igv);
    }

    // Inicialización segura para evitar NullPointerException en Thymeleaf
    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (subTotal == null) subTotal = BigDecimal.ZERO;
        if (igv == null) igv = BigDecimal.ZERO;
        if (montoTotal == null) montoTotal = BigDecimal.ZERO;

        // Limpiar proveedor vacío
        if (proveedor != null && (proveedor.getIdProveedor() == null || proveedor.getIdProveedor() == 0)) {
            proveedor = null;
        }
    }
}