package pe.edu.unasam.salesapp.entities;
import jakarta.persistence.*;
@Entity
@Table(name = "estado_asignaciones")
public class EstadosAsignacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_asignacion")
    private Integer idEstadoAsignacion;
    @Column(name = "estado", length = 20, nullable = false)
    private String estado;
    // Constructors
    public EstadosAsignacion() {
    }
    public EstadosAsignacion(Integer idEstadoAsignacion, String estado) {
        this.idEstadoAsignacion = idEstadoAsignacion;
        this.estado = estado;
    }
    // Getters and Setters
    public Integer getIdEstadoAsignacion() {
        return idEstadoAsignacion;
    }
    public void setIdEstadoAsignacion(Integer idEstadoAsignacion) {
        this.idEstadoAsignacion = idEstadoAsignacion;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    @Override
    public String toString() {
        return "EstadosAsignacion{" +
                "idEstadoAsignacion=" + idEstadoAsignacion +
                ", estado='" + estado + '\'' +
                '}';
    }
}
