package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_comprobante")
@Data
@NoArgsConstructor
public class TipoComprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_comprobante")
    private Integer idTipoComprobante;

    @Column(name = "descripcion", nullable = false, length = 60)
    private String nombre; // Ejemplo: "Boleta Simple (Anónima)", "Boleta Nominativa", "Factura"
}