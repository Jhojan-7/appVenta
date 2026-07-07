package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clientes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Clientes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "numero_doc", nullable = false, length = 11)
    private String numeroDoc;

    @Column(name = "razon_social", length = 100)
    private String razonSocial;

    @Column(name = "apellido_paterno", length = 50)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", length = 45)
    private String apellidoMaterno;

    @Column(name = "nombres", length = 70)
    private String nombres;

    @Column(name = "direccion", length = 70)
    private String direccion;

    @Column(name = "celular", length = 9)
    private String celular;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_tipo_documento", referencedColumnName = "id_tipo_documento")
    private TipoDocumento tipoDocumento;

    public String getNombreCompleto() {
        if (this.razonSocial != null && !this.razonSocial.trim().isEmpty()) {
            return this.razonSocial;
        }
        String ap = this.apellidoPaterno != null ? this.apellidoPaterno : "";
        String am = this.apellidoMaterno != null ? this.apellidoMaterno : "";
        String nom = this.nombres != null ? this.nombres : "";
        return (ap + " " + am + " " + nom).trim();
    }
}