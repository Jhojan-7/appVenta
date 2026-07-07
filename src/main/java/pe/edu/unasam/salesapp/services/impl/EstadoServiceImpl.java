package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Estado;
import pe.edu.unasam.salesapp.repository.EstadoRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.EstadoService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstadoServiceImpl implements EstadoService {

    private final EstadoRepository estadoRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<Estado> listarTodos() {
        return estadoRepository.findAll();
    }

    @Override
    public Optional<Estado> buscarPorId(Integer id) {
        return estadoRepository.findById(id);
    }

    @Override
    public void poblarModelFormulario(Model model, Estado estado, Integer idEditando) {
        List<Estado> estados = listarTodos();

        Map<Integer, Long> conteoPorEstado = productoRepository.contarPorEstado()
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        estados.forEach(e -> e.setTotalProductos(
                conteoPorEstado.getOrDefault(e.getIdEstadoProducto(), 0L)
        ));

        model.addAttribute("estado_producto", estado);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("estados", estados);
        model.addAttribute("total_estados", estados.size());
        model.addAttribute("con_productos", conteoPorEstado.values().stream().mapToLong(Long::longValue).sum());
    }

    @Override
    public ResultadoOperacion registrar(Integer idEstadoProducto, String estado) {
        if (estado == null || estado.isBlank()) {
            return new ResultadoOperacion(false, "El estado no puede estar vacío", "error");
        }
        Estado e = new Estado();
        if (idEstadoProducto != null) e.setIdEstadoProducto(idEstadoProducto);
        e.setEstado(estado);
        estadoRepository.save(e);
        return new ResultadoOperacion(true, "Estado guardado correctamente", "success");
    }

    @Override
    public ResultadoOperacion actualizar(Integer id, String estado) {
        Estado e = new Estado();
        e.setIdEstadoProducto(id);
        e.setEstado(estado);
        estadoRepository.save(e);
        return new ResultadoOperacion(true, "Estado actualizado correctamente", "success");
    }
}