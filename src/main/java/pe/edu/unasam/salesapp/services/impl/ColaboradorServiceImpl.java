package pe.edu.unasam.salesapp.services.impl;
import pe.edu.unasam.salesapp.entities.Asignaciones;
import pe.edu.unasam.salesapp.entities.Cargos;
import pe.edu.unasam.salesapp.entities.Colaborador;
import pe.edu.unasam.salesapp.entities.EstadosAsignacion;
import pe.edu.unasam.salesapp.repository.AsignacionesRepository;
import pe.edu.unasam.salesapp.repository.CargosRepository;
import pe.edu.unasam.salesapp.repository.ColaboradorRepository;
import pe.edu.unasam.salesapp.repository.EstadosAsignacionRepository;
import pe.edu.unasam.salesapp.services.ColaboradorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Service
public class ColaboradorServiceImpl implements ColaboradorService {
    private final ColaboradorRepository colaboradorRepository;
    private final AsignacionesRepository asignacionesRepository;
    private final CargosRepository cargosRepository;
    private final EstadosAsignacionRepository estadosAsignacionRepository;
    @Autowired
    public ColaboradorServiceImpl(ColaboradorRepository colaboradorRepository,
                                  AsignacionesRepository asignacionesRepository,
                                  CargosRepository cargosRepository,
                                  EstadosAsignacionRepository estadosAsignacionRepository) {
        this.colaboradorRepository = colaboradorRepository;
        this.asignacionesRepository = asignacionesRepository;
        this.cargosRepository = cargosRepository;
        this.estadosAsignacionRepository = estadosAsignacionRepository;
    }
    @Override
    @Transactional(readOnly = true)
    public List<Colaborador> listarTodos() {
        return colaboradorRepository.findAll();
    }
    @Override
    @Transactional(readOnly = true)
    public Colaborador buscarPorId(Integer id) {
        Optional<Colaborador> optColaborador = colaboradorRepository.findById(id);
        if (optColaborador.isPresent()) {
            Colaborador colaborador = optColaborador.get();

            // Buscar la asignación activa o en su defecto la más reciente
            Asignaciones asignacion = asignacionesRepository
                    .findFirstByColaboradorIdColaboradorAndFechaFinIsNull(id)
                    .orElseGet(() -> asignacionesRepository
                            .findFirstByColaboradorIdColaboradorOrderByFechaIngresoDesc(id)
                            .orElse(null));
            // Si hay una asignación, poblamos los campos transient para que se muestren en el formulario
            if (asignacion != null) {
                colaborador.setFechaIngreso(asignacion.getFechaIngreso());
                if (asignacion.getCargo() != null) {
                    colaborador.setCargo(asignacion.getCargo());
                }
                if (asignacion.getEstado() != null) {
                    colaborador.setEstado(asignacion.getEstado());
                }
            }
            return colaborador;
        }
        return null;
    }
    @Override
    @Transactional
    public Colaborador guardar(Colaborador colaborador) {
        // 1. Validar y resguardar campos no editables si es una edición
        Colaborador colaboradorToSave;
        if (colaborador.getIdColaborador() != null && colaborador.getIdColaborador() != 0) {
            Colaborador existente = colaboradorRepository.findById(colaborador.getIdColaborador())
                    .orElseThrow(() -> new IllegalArgumentException("Colaborador no encontrado"));

            // Los campos DNI, nombres y apellidos NO se deben permitir modificar
            existente.setCelular(colaborador.getCelular());
            existente.setDireccion(colaborador.getDireccion());
            colaboradorToSave = existente;
        } else {
            colaboradorToSave = colaborador;
        }
        Colaborador savedColaborador = colaboradorRepository.save(colaboradorToSave);
        // 2. Resolver Cargo y EstadoAsignacion de la base de datos a partir de los IDs vinculados en el formulario
        Cargos cargo = null;
        if (colaborador.getCargo() != null && colaborador.getCargo().getIdCargo() != null) {
            cargo = cargosRepository.findById(colaborador.getCargo().getIdCargo()).orElse(null);
        }
        EstadosAsignacion estado = null;
        if (colaborador.getEstado() != null && colaborador.getEstado().getIdEstadoAsignacion() != null) {
            estado = estadosAsignacionRepository.findById(colaborador.getEstado().getIdEstadoAsignacion()).orElse(null);
        }
        // 3. Crear o actualizar la asignación
        if (cargo != null && estado != null) {
            // Buscamos si ya tiene una asignación activa (en caso de edición)
            Asignaciones asignacion = asignacionesRepository
                    .findFirstByColaboradorIdColaboradorAndFechaFinIsNull(savedColaborador.getIdColaborador())
                    .orElse(new Asignaciones());
            asignacion.setColaborador(savedColaborador);
            asignacion.setCargo(cargo);
            asignacion.setEstado(estado);

            // Establecer la fecha de ingreso (si no se envía en el formulario, se asume la fecha actual)
            if (colaborador.getFechaIngreso() != null) {
                asignacion.setFechaIngreso(colaborador.getFechaIngreso());
            } else if (asignacion.getFechaIngreso() == null) {
                asignacion.setFechaIngreso(LocalDate.now());
            }
            asignacionesRepository.save(asignacion);
        }
        return savedColaborador;
    }
    @Override
    @Transactional(readOnly = true)
    public List<Colaborador> buscarPorDni(String dni) {
        return colaboradorRepository.findByDniContaining(dni);
    }
    @Override
    @Transactional(readOnly = true)
    public List<Colaborador> buscarPorApellido(String apellido) {
        return colaboradorRepository.findByApellidoPaternoContainingIgnoreCaseOrApellidoMaternoContainingIgnoreCaseOrNombresContainingIgnoreCase(apellido, apellido, apellido);
    }
}