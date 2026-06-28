package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "id_producto", length = 8)
    private String idProducto;

    @Column(name = "nombre_producto", nullable = false)
    private String nombreProducto;

    @Column(name = "precio_compra", nullable = false)
    private Double precioCompra;

    @Column(name = "precio_venta", nullable = false)
    private Double precioVenta;

    @Column(name = "stock")
    private Integer stock = 0;

    @Column(name = "stock_minimo")
    private Integer stockMinimo = 0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_categoria")
    private CategoriaProducto categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_calidad_producto")
    private CalidadProducto calidadProducto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_estado_producto")
    private EstadoProducto estadoProducto;
}