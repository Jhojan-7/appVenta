package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Categoria;
import pe.edu.unasam.salesapp.repository.CategoriaRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.CategoriaService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    @Override
    public Optional<Categoria> buscarPorId(Integer id) {
        return categoriaRepository.findById(id);
    }

    @Override
    public void poblarModelFormulario(Model model, Categoria categoria, Integer idEditando) {
        List<Categoria> categorias = listarTodas();

        Map<Integer, Long> conteo = productoRepository.contarPorCategoria()
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        categorias.forEach(c -> c.setTotalProductos(
                conteo.getOrDefault(c.getIdCategoria(), 0L)
        ));

        model.addAttribute("categoria", categoria);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("categorias", categorias);
        model.addAttribute("total_categorias", categorias.size());
        model.addAttribute("con_productos", conteo.values().stream().mapToLong(Long::longValue).sum());
    }

    @Override
    public ResultadoOperacion registrar(Categoria categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            return new ResultadoOperacion(false, "La categoría no puede estar vacía", "error");
        }
        categoriaRepository.save(categoria);
        return new ResultadoOperacion(true, "Categoría guardada correctamente", "success");
    }

    @Override
    public ResultadoOperacion actualizar(Integer id, Categoria categoria) {
        categoria.setIdCategoria(id);
        categoriaRepository.save(categoria);
        return new ResultadoOperacion(true, "Categoría actualizada correctamente", "success");
    }
}