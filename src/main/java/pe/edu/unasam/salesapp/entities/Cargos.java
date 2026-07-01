package pe.edu.unasam.salesapp.entities;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name = "cargos")
public class Cargos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cargo")
    private Integer idCargo;
    @Column(name = "cargo", length = 100, nullable = false)
    private String cargo;
    @Column(name = "sueldo", precision = 10, scale = 2, nullable = false)
    private BigDecimal sueldo;
    // Constructors
    public Cargos() {
    }
    public Cargos(Integer idCargo, String cargo, BigDecimal sueldo) {
        this.idCargo = idCargo;
        this.cargo = cargo;
        this.sueldo = sueldo;
    }
    // Getters and Setters
    public Integer getIdCargo() {
        return idCargo;
    }
    public void setIdCargo(Integer idCargo) {
        this.idCargo = idCargo;
    }
    public String getCargo() {
        return cargo;
    }
    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
    public BigDecimal getSueldo() {
        return sueldo;
    }
    public void setSueldo(BigDecimal sueldo) {
        this.sueldo = sueldo;
    }
    @Override
    public String toString() {
        return "Cargos{" +
                "idCargo=" + idCargo +
                ", cargo='" + cargo + '\'' +
                ", sueldo=" + sueldo +
                '}';
    }
}
