package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.repository.CalidadRepository;
import pe.edu.unasam.salesapp.repository.CategoriaRepository;
import pe.edu.unasam.salesapp.repository.EstadoRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.ProductoService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CalidadRepository calidadRepository;
    private final EstadoRepository estadoRepository;

    @Override
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(String id) {
        return productoRepository.findById(id);
    }

    @Override
    public void poblarModelFormulario(Model model, Producto producto, String idEditando) {
        List<Producto> productos = listarTodos();

        model.addAttribute("producto", producto);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("productos", productos);

        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("calidades", calidadRepository.findAll());
        model.addAttribute("estados", estadoRepository.findAll());

        model.addAttribute("totalProductos", productos.size());

        long disponibles = productos.stream()
                .filter(p -> p.getEstadoProducto() != null &&
                        "Disponible".equalsIgnoreCase(p.getEstadoProducto().getEstado()))
                .count();
        model.addAttribute("disponibles", disponibles);

        long stockBajo = productos.stream()
                .filter(p -> p.getStock() != null && p.getStockMinimo() != null &&
                        p.getStock() <= p.getStockMinimo())
                .count();
        model.addAttribute("stockBajo", stockBajo);

        BigDecimal valorInventario = productos.stream()
                .map(p -> {
                    BigDecimal stock = p.getStock() == null ? BigDecimal.ZERO : BigDecimal.valueOf(p.getStock());
                    BigDecimal precio = p.getPrecioCompra() == null ? BigDecimal.ZERO : p.getPrecioCompra();
                    return stock.multiply(precio);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("valorInventario", String.format("%.2f", valorInventario));
    }

    @Override
    public ResultadoOperacion registrar(Producto producto) {
        if (producto.getNombreProducto() == null || producto.getNombreProducto().isBlank()
                || producto.getPrecioCompra() == null
                || producto.getPrecioVenta() == null) {
            return new ResultadoOperacion(false, "Complete los campos obligatorios", "error");
        }

        if (producto.getIdProducto() == null || producto.getIdProducto().isBlank()) {
            producto.setIdProducto(generarCodigo());
        }

        productoRepository.save(producto);
        return new ResultadoOperacion(true, "Producto guardado con código: " + producto.getIdProducto(), "success");
    }

    @Override
    public ResultadoOperacion actualizar(String id, Producto producto) {
        producto.setIdProducto(id);
        productoRepository.save(producto);
        return new ResultadoOperacion(true, "Producto actualizado correctamente", "success");
    }

    private String generarCodigo() {
        int siguiente = productoRepository.findAll().size() + 1;
        return String.format("P%04d", siguiente);
    }


    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPorNombreOCodigo(String term) {
        // Ejecuta la consulta personalizada JPQL evitando errores por nombres largos de Hibernate
        return productoRepository.buscarPorCodigoONombre(term);
    }


    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }
}