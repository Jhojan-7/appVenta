package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.Immutable;

@Data
@Entity
@Immutable
@Table(name = "vista_alerta_inventario")
public class VistaAlertaInventario {

    @Id
    @Column(name = "id_producto")
    private String idProducto;

    @Column(name = "nombre_producto")
    private String nombreProducto;

    private String categoria;
    private Integer stock;

    @Column(name = "estado_alerta")
    private String estadoAlerta;
}