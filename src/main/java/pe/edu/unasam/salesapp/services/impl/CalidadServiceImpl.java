package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Calidad;
import pe.edu.unasam.salesapp.repository.CalidadRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.CalidadService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalidadServiceImpl implements CalidadService {

    private final CalidadRepository calidadRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<Calidad> listarTodas() {
        return calidadRepository.findAll();
    }

    @Override
    public Optional<Calidad> buscarPorId(Integer id) {
        return calidadRepository.findById(id);
    }

    @Override
    public List<Calidad> buscarPorDescripcion(String descripcion) {
        return calidadRepository.findByDescripcionContainingIgnoreCase(descripcion);
    }

    @Override
    public void poblarModelFormulario(Model model, Calidad calidad, Integer idEditando) {
        List<Calidad> calidades = listarTodas();

        Map<Integer, Long> conteo = productoRepository.contarPorCalidad()
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        calidades.forEach(c -> c.setTotalProductos(
                conteo.getOrDefault(c.getIdCalidadProducto(), 0L)
        ));

        model.addAttribute("calidad_producto", calidad);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("calidades", calidades);
        model.addAttribute("total_niveles", calidades.size());
        model.addAttribute("con_productos", conteo.values().stream().mapToLong(Long::longValue).sum());
    }

    @Override
    public ResultadoOperacion registrar(Calidad calidad) {
        if (calidad.getDescripcion() == null || calidad.getDescripcion().isBlank()) {
            return new ResultadoOperacion(false, "La calidad no puede estar vacía", "error");
        }
        calidadRepository.save(calidad);
        return new ResultadoOperacion(true, "Calidad guardada correctamente", "success");
    }

    @Override
    public ResultadoOperacion actualizar(Integer id, Calidad calidad) {
        calidad.setIdCalidadProducto(id);
        calidadRepository.save(calidad);
        return new ResultadoOperacion(true, "Calidad actualizada correctamente", "success");
    }
}