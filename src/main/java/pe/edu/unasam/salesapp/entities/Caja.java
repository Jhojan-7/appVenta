package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "caja")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Caja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_caja")
    private Integer idCaja;

    @Column(name = "nombre", nullable = false, length = 25)
    private String nombre;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    // CORRECCIÓN: Mapeado como Objeto Relacional
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_estado_caja", nullable = false)
    private EstadoCaja estadoCaja;
}