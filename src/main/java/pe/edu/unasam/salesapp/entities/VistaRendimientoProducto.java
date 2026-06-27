package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Immutable
@Table(name = "vista_rendimiento_productos")
public class VistaRendimientoProducto {

    @Id
    @Column(name = "id_producto")
    private String idProducto;

    @Column(name = "nombre_producto")
    private String nombreProducto;

    private String categoria;
    private Integer stock;

    @Column(name = "estado_producto")
    private String estadoProducto;

    @Column(name = "fecha_venta")
    private LocalDate fechaVenta;

    @Column(name = "unidades_vendidas")
    private Integer unidadesVendidas;

    @Column(name = "monto_venta")
    private BigDecimal montoVenta;
}