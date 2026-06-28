/*package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "proveedores")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Long idProveedor;

    @Column(name = "numero_doc", nullable = false, length = 11)
    private String numeroDoc;

    @Column(name = "razon_social", nullable = false, length = 100)
    private String razonSocial;

    @Column(nullable = false, length = 12)
    private String telefono;

    @Column(nullable = false, length = 100)
    private String direccion;

    @Column(length = 70)
    private String correo;

    @Column(name = "fk_id_tipo_documento", nullable = false)
    private Long fkIdTipoDocumento;
}*/