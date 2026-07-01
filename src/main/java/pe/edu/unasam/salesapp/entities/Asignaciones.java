package pe.edu.unasam.salesapp.entities;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name = "asignaciones")
public class Asignaciones {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Integer idAsignacion;
    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;
    @Column(name = "fecha_fin")
    private LocalDate fechaFin;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_colaborador", nullable = false)
    private Colaborador colaborador;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_cargo", nullable = false)
    private Cargos cargo;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_estado_asignacion", nullable = false)
    private EstadosAsignacion estado;
    // Constructors
    public Asignaciones() {
    }
    public Asignaciones(Integer idAsignacion, LocalDate fechaIngreso, LocalDate fechaFin, Colaborador colaborador, Cargos cargo, EstadosAsignacion estado) {
        this.idAsignacion = idAsignacion;
        this.fechaIngreso = fechaIngreso;
        this.fechaFin = fechaFin;
        this.colaborador = colaborador;
        this.cargo = cargo;
        this.estado = estado;
    }
    // Getters and Setters
    public Integer getIdAsignacion() {
        return idAsignacion;
    }
    public void setIdAsignacion(Integer idAsignacion) {
        this.idAsignacion = idAsignacion;
    }
    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }
    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
    public LocalDate getFechaFin() {
        return fechaFin;
    }
    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }
    public Colaborador getColaborador() {
        return colaborador;
    }
    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }
    public Cargos getCargo() {
        return cargo;
    }
    public void setCargo(Cargos cargo) {
        this.cargo = cargo;
    }
    public EstadosAsignacion getEstado() {
        return estado;
    }
    public void setEstado(EstadosAsignacion estado) {
        this.estado = estado;
    }
    @Override
    public String toString() {
        return "Asignaciones{" +
                "idAsignacion=" + idAsignacion +
                ", fechaIngreso=" + fechaIngreso +
                ", fechaFin=" + fechaFin +
                '}';
    }
}