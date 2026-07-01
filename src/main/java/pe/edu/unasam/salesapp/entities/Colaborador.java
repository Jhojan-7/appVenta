package pe.edu.unasam.salesapp.entities;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "colaboradores")
public class Colaborador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_colaborador")
    private Integer idColaborador;
    @Column(name = "dni", length = 8, nullable = false, unique = true)
    private String dni;
    @Column(name = "apellido_paterno", length = 50, nullable = false)
    private String apellidoPaterno;
    @Column(name = "apellido_materno", length = 50, nullable = false)
    private String apellidoMaterno;
    @Column(name = "nombres", length = 70, nullable = false)
    private String nombres;
    @Column(name = "celular", length = 9, nullable = false)
    private String celular;
    @Column(name = "direccion", length = 100, nullable = false)
    private String direccion;
    @OneToMany(mappedBy = "colaborador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Asignaciones> asignaciones = new ArrayList<>();
    // Transient fields for easy Thymeleaf binding with the form
    @Transient
    private LocalDate fechaIngreso;
    @Transient
    private Cargos cargo = new Cargos();
    @Transient
    private EstadosAsignacion estado = new EstadosAsignacion();
    // Constructors
    public Colaborador() {
    }
    public Colaborador(Integer idColaborador, String dni, String apellidoPaterno, String apellidoMaterno, String nombres, String celular, String direccion) {
        this.idColaborador = idColaborador;
        this.dni = dni;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.nombres = nombres;
        this.celular = celular;
        this.direccion = direccion;
    }
    // Getters and Setters
    public Integer getIdColaborador() {
        return idColaborador;
    }
    public void setIdColaborador(Integer idColaborador) {
        this.idColaborador = idColaborador;
    }
    public String getDni() {
        return dni;
    }
    public void setDni(String dni) {
        this.dni = dni;
    }
    public String getApellidoPaterno() {
        return apellidoPaterno;
    }
    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }
    public String getApellidoMaterno() {
        return apellidoMaterno;
    }
    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }
    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }
    public String getCelular() {
        return celular;
    }
    public void setCelular(String celular) {
        this.celular = celular;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public List<Asignaciones> getAsignaciones() {
        return asignaciones;
    }
    public void setAsignaciones(List<Asignaciones> asignaciones) {
        this.asignaciones = asignaciones;
    }
    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }
    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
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
        return "Colaborador{" +
                "idColaborador=" + idColaborador +
                ", dni='" + dni + '\'' +
                ", apellidoPaterno='" + apellidoPaterno + '\'' +
                ", apellidoMaterno='" + apellidoMaterno + '\'' +
                ", nombres='" + nombres + '\'' +
                ", celular='" + celular + '\'' +
                ", direccion='" + direccion + '\'' +
                '}';
    }
}
