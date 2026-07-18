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

            // Buscar la asignación activa o la más reciente
            Asignaciones asignacion = asignacionesRepository
                    .findFirstByColaboradorIdColaboradorAndFechaFinIsNull(id)
                    .orElseGet(() -> asignacionesRepository
                            .findFirstByColaboradorIdColaboradorOrderByFechaIngresoDesc(id)
                            .orElse(null));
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
        normalizarDatosUnicos(colaborador);
        validarDatosUnicos(colaborador);

        Colaborador colaboradorToSave;
        if (colaborador.getIdColaborador() != null && colaborador.getIdColaborador() != 0) {
            // EDICIÓN
            Colaborador existente = colaboradorRepository.findById(colaborador.getIdColaborador())
                    .orElseThrow(() -> new IllegalArgumentException("Colaborador no encontrado"));

            // Actualizar solo campos permitidos
            existente.setCelular(colaborador.getCelular());
            existente.setDireccion(colaborador.getDireccion());
            existente.setFechaIngreso(colaborador.getFechaIngreso());

            colaboradorToSave = existente;
        } else {
            // NUEVO
            colaboradorToSave = colaborador;
        }

        // Guardar colaborador
        Colaborador savedColaborador = colaboradorRepository.save(colaboradorToSave);

        // === MANEJO DE ASIGNACIÓN ===
        if (colaborador.getCargo() != null && colaborador.getCargo().getIdCargo() != null &&
                colaborador.getEstado() != null && colaborador.getEstado().getIdEstadoAsignacion() != null) {

            Cargos cargo = cargosRepository.findById(colaborador.getCargo().getIdCargo()).orElse(null);
            EstadosAsignacion estado = estadosAsignacionRepository.findById(colaborador.getEstado().getIdEstadoAsignacion()).orElse(null);

            if (cargo != null && estado != null) {
                Asignaciones asignacion;

                // Buscar asignación activa
                Optional<Asignaciones> asignacionOpt = asignacionesRepository
                        .findFirstByColaboradorIdColaboradorAndFechaFinIsNull(savedColaborador.getIdColaborador());

                if (asignacionOpt.isPresent()) {
                    asignacion = asignacionOpt.get();
                } else {
                    asignacion = new Asignaciones();
                    asignacion.setColaborador(savedColaborador);
                }

                asignacion.setCargo(cargo);
                asignacion.setEstado(estado);

                if (colaborador.getFechaIngreso() != null) {
                    asignacion.setFechaIngreso(colaborador.getFechaIngreso());
                } else if (asignacion.getFechaIngreso() == null) {
                    asignacion.setFechaIngreso(LocalDate.now());
                }
                asignacionesRepository.save(asignacion);
            }
        }
        return savedColaborador;
    }

    private void normalizarDatosUnicos(Colaborador colaborador) {
        colaborador.setDni(normalizar(colaborador.getDni()));
        colaborador.setNombres(normalizar(colaborador.getNombres()));
        colaborador.setApellidoPaterno(normalizar(colaborador.getApellidoPaterno()));
        colaborador.setApellidoMaterno(normalizar(colaborador.getApellidoMaterno()));
        colaborador.setCelular(normalizar(colaborador.getCelular()));
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim().replaceAll("\\s+", " ");
    }

    private void validarDatosUnicos(Colaborador colaborador) {
        Integer idColaborador = colaborador.getIdColaborador() == null ? 0 : colaborador.getIdColaborador();

        if (colaboradorRepository.existsByDniAndIdColaboradorNot(colaborador.getDni(), idColaborador)) {
            throw new IllegalArgumentException("Ya existe un colaborador registrado con el mismo DNI.");
        }

        if (colaboradorRepository.existsByNombreCompletoAndIdColaboradorNot(
                colaborador.getNombres(),
                colaborador.getApellidoPaterno(),
                colaborador.getApellidoMaterno(),
                idColaborador)) {
            throw new IllegalArgumentException("Ya existe un colaborador registrado con los mismos nombres y apellidos.");
        }

        if (colaboradorRepository.existsByCelularAndIdColaboradorNot(colaborador.getCelular(), idColaborador)) {
            throw new IllegalArgumentException("Ya existe un colaborador registrado con el mismo número de celular.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Colaborador> buscarPorDni(String dni) {
        return colaboradorRepository.findByDniContaining(dni);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Colaborador> buscarPorApellido(String apellido) {
        return colaboradorRepository.findByApellidoPaternoContainingIgnoreCaseOrApellidoMaternoContainingIgnoreCaseOrNombresContainingIgnoreCase(
                apellido, apellido, apellido);
    }
}