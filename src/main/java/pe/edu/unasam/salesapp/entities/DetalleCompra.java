package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "detalle_compra")
public class DetalleCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_compra")
    private Integer idDetalleCompra;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)  // Cambiado a LAZY para mejor rendimiento
    @JoinColumn(name = "fk_id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_compra", nullable = false)
    private Compra compra;

    // ==================== MÉTODOS DE AYUDA ====================

    /**
     * Calcula el total del item (cantidad * precio unitario)
     */
    @PrePersist
    @PreUpdate
    public void calcularTotal() {
        if (cantidad != null && precioUnitario != null) {
            this.total = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        }
    }

    /**
     * Constructor de conveniencia
     */
    public DetalleCompra(Producto producto, Integer cantidad, BigDecimal precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public DetalleCompra() {
        // Constructor vacío requerido por JPA
    }
}