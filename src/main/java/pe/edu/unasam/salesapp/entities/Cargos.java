package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "cargos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cargos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cargo")
    private Integer idCargo;

    @Column(name = "cargo", length = 100, nullable = false)
    private String cargo;

    @Column(name = "sueldo", precision = 10, scale = 2, nullable = false)
    private BigDecimal sueldo;
}