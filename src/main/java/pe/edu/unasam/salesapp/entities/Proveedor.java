package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
    @Column(name = "id_proveedor", nullable = false)
    private Integer idProveedor;

    @NotBlank(message = "El número de documento es obligatorio")
    @Column(name = "numero_doc", nullable = false, length = 11)
    private String numeroDoc;

    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 100, message = "La razón social no debe superar 100 caracteres")
    @Column(name = "razon_social", nullable = false, length = 100)
    private String razonSocial;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 12, message = "El teléfono no debe superar 12 caracteres")
    @Pattern(regexp = "^[0-9]+$", message = "El teléfono solo debe contener números")
    @Column(name = "telefono", nullable = false, length = 12)
    private String telefono;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 100, message = "La dirección no debe superar 100 caracteres")
    @Column(name = "direccion", nullable = false, length = 100)
    private String direccion;

    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 70, message = "El correo no debe superar 70 caracteres")
    @Column(name = "correo", length = 70)
    private String correo;

    @NotNull(message = "Debe seleccionar un tipo de documento")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_tipo_documento", nullable = false)
    private TipoDocumento tipoDocumento;

    @AssertTrue(message = "El número de documento debe tener exactamente 8 dígitos para DNI o 11 para RUC.")
    private boolean isNumeroDocumentoValido() {
        if (tipoDocumento == null || tipoDocumento.getIdTipoDocumento() == null || numeroDoc == null) {
            return true; // Si faltan datos base, deja que @NotNull o @NotBlank actúen primero
        }

        String docLimpio = numeroDoc.trim();
        int idTipo = tipoDocumento.getIdTipoDocumento();

        if (idTipo == 1) { // DNI
            return docLimpio.matches("^[0-9]{8}$");
        } else if (idTipo == 2) { // RUC
            return docLimpio.matches("^[0-9]{11}$");
        }

        return true;
    }
}