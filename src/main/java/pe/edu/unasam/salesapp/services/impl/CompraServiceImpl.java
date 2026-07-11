package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Compra;
import pe.edu.unasam.salesapp.entities.DetalleCompra;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.entities.Proveedor;
import pe.edu.unasam.salesapp.repository.CompraRepository;
import pe.edu.unasam.salesapp.repository.DetalleCompraRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.CompraService;
import pe.edu.unasam.salesapp.services.ProveedorService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ProductoRepository productoRepository;
    private final ProveedorService proveedorService;

    @Override
    public List<Compra> listarTodas() {
        return compraRepository.findAll();
    }

    @Override
    public Optional<Compra> buscarPorId(Integer id) {
        return compraRepository.findById(id);
    }

    @Override
    public void eliminar(Integer id) {
        compraRepository.deleteById(id);
    }

    @Override
    public void poblarModelFormulario(Model model, Compra compra, Integer idEditando) {
        if (compra.getProveedor() == null) {
            compra.setProveedor(new Proveedor());
        }

        model.addAttribute("compra", compra);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("compras", listarTodas());
        model.addAttribute("proveedores", proveedorService.listarProveedores());
        model.addAttribute("productos", productoRepository.findAll());

        model.addAttribute("totalCompras", listarTodas().size());
        model.addAttribute("montoTotalGeneral", sumarMontoTotal());
        model.addAttribute("igvTotalGeneral", sumarIgv());
        model.addAttribute("cantidadProveedores", contarProveedores());
    }

    @Override
    @Transactional
    public ResultadoOperacion registrar(Compra compra) {
        ResultadoOperacion validacion = validar(compra);
        if (validacion != null) return validacion;

        prepararDetalles(compra);
        compraRepository.save(compra);
        aumentarStock(compra.getDetalles());
        return new ResultadoOperacion(true, "Compra guardada correctamente", "success");
    }

    @Override
    @Transactional
    public ResultadoOperacion actualizar(Integer id, Compra compra) {
        compra.setIdCompra(id);

        ResultadoOperacion validacion = validar(compra);
        if (validacion != null) return validacion;

        // 1. Revertir el stock aportado por la versión anterior de esta compra
        List<DetalleCompra> detallesViejos = detalleCompraRepository.findByCompra_IdCompra(id);
        revertirStock(detallesViejos);

        // 2. Eliminar detalles viejos
        detalleCompraRepository.deleteByCompra_IdCompra(id);

        // 3. Preparar y guardar los nuevos detalles
        prepararDetalles(compra);
        compraRepository.save(compra);

        // 4. Aplicar el stock de los nuevos detalles
        aumentarStock(compra.getDetalles());

        return new ResultadoOperacion(true, "Compra actualizada correctamente", "success");
    }

    @Override
    public BigDecimal sumarMontoTotal() {
        return compraRepository.sumMontoTotal();
    }

    @Override
    public BigDecimal sumarIgv() {
        return compraRepository.sumIgv();
    }

    @Override
    public Long contarProveedores() {
        return compraRepository.countProveedoresDistintos();
    }

    /* ── privados ── */

    private ResultadoOperacion validar(Compra compra) {
        if (compra.getFecha() == null) {
            return new ResultadoOperacion(false, "La fecha es obligatoria", "error");
        }
        if (compra.getProveedor() == null || compra.getProveedor().getIdProveedor() == null) {
            return new ResultadoOperacion(false, "Seleccione un proveedor", "error");
        }
        if (compra.getDetalles() == null || compra.getDetalles().isEmpty()) {
            return new ResultadoOperacion(false, "Agregue al menos un producto a la compra", "error");
        }
        return null;
    }

    private void prepararDetalles(Compra compra) {
        for (DetalleCompra det : compra.getDetalles()) {
            if (det.getProducto() != null && det.getProducto().getIdProducto() != null) {
                Producto productoReal = productoRepository.findById(det.getProducto().getIdProducto())
                        .orElse(null);
                det.setProducto(productoReal);
            }
            det.setCompra(compra);
            det.calcularTotal();
        }
        compra.recalcularTotales();
    }

    private void aumentarStock(List<DetalleCompra> detalles) {
        for (DetalleCompra det : detalles) {
            Producto producto = det.getProducto();
            if (producto == null || det.getCantidad() == null) continue;

            Integer stockActual = producto.getStock() == null ? 0 : producto.getStock();
            producto.setStock(stockActual + det.getCantidad());
            productoRepository.save(producto);
        }
    }

    private void revertirStock(List<DetalleCompra> detalles) {
        for (DetalleCompra det : detalles) {
            Producto producto = det.getProducto();
            if (producto == null || det.getCantidad() == null) continue;

            Integer stockActual = producto.getStock() == null ? 0 : producto.getStock();
            int nuevoStock = stockActual - det.getCantidad();
            producto.setStock(Math.max(nuevoStock, 0));
            productoRepository.save(producto);
        }
    }
}