package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "id_producto", length = 8)
    private String idProducto;

    @Column(name = "nombre_producto", nullable = false)
    private String nombreProducto;

    @Column(name = "precio_compra", nullable = false, precision = 10, scale = 2)
    private BigDecimal   precioCompra;

    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal   precioVenta;

    @Column(name = "stock")
    private Integer stock = 0;

    @Column(name = "stock_minimo")
    private Integer stockMinimo = 0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_categoria")
    private CategoriaProducto categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_calidad_producto")
    private Calidad calidadProducto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_estado_producto")
    private EstadoProducto estadoProducto;
}