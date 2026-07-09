package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 60, message = "La descripción no puede superar los 60 caracteres")
    @Column(name = "descripcion", nullable = false, length = 60)
    private String nombre; // Ejemplo: "Boleta Simple (Anónima)", "Boleta Nominativa", "Factura"

    // Campo auxiliar para mostrar las ventas calculadas en la vista (no se persiste)
    @Transient
    private Long cantidadVentas = 0L;
}