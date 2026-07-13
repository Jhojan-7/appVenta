package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.*;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.repository.TurnoCajaRepository;
import pe.edu.unasam.salesapp.repository.VentaRepository;
import pe.edu.unasam.salesapp.services.ClientesService;
import pe.edu.unasam.salesapp.services.VentaService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired private VentaRepository ventaRepository;
    @Autowired private TurnoCajaRepository turnoCajaRepository;
    @Autowired private ClientesService clientesService;
    @Autowired private ProductoRepository productoRepository; // Inyectar repositorio de productos

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    @Override
    @Transactional
    public Venta registrarVenta(Venta venta) {
        TurnoCaja turnoActivo = turnoCajaRepository.findTurnoActivo()
                .orElseThrow(() -> new RuntimeException("Operación Denegada: Debe abrir un turno de caja."));

        venta.setTurnoCaja(turnoActivo);

        if (venta.getTipoComprobante() != null && "BOLETA_SIMPLE".equalsIgnoreCase(venta.getTipoComprobante().getNombre())) {
            List<Clientes> clientesDefecto = clientesService.buscarPorDocumento("00000000");
            if (clientesDefecto.isEmpty()) throw new RuntimeException("Error: No se encontró al cliente genérico.");
            venta.setCliente(clientesDefecto.get(0));
        }

        BigDecimal totalCalculado = BigDecimal.ZERO;

        if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                // LÓGICA DE STOCK SEGURA Y EN TIEMPO REAL
                Producto productoDB = productoRepository.findById(detalle.getProducto().getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

                if (productoDB.getStock() < detalle.getCantidad()) {
                    throw new RuntimeException("Stock insuficiente para el producto: " + productoDB.getNombreProducto() + ". Stock actual: " + productoDB.getStock());
                }

                // Descontar stock
                productoDB.setStock(productoDB.getStock() - detalle.getCantidad());
                productoRepository.save(productoDB);

                detalle.setVenta(venta);
                BigDecimal itemSubTotal = detalle.getPrecioUnitario().multiply(new BigDecimal(detalle.getCantidad()));
                detalle.setSubtotal(itemSubTotal);
                totalCalculado = totalCalculado.add(itemSubTotal);
            }
        }

        BigDecimal divisorIGV = new BigDecimal("1.18");
        BigDecimal subTotal = totalCalculado.divide(divisorIGV, 2, RoundingMode.HALF_UP);
        BigDecimal igvTotal = totalCalculado.subtract(subTotal).setScale(2, RoundingMode.HALF_UP);

        venta.setSubTotal(subTotal);
        venta.setIgvTotal(igvTotal);
        venta.setMontoTotal(totalCalculado);

        if (venta.getMontoRecibido() != null) {
            BigDecimal vueltoCalculado = venta.getMontoRecibido().subtract(totalCalculado);
            if (vueltoCalculado.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Operación Denegada: Monto recibido insuficiente.");
            }
            venta.setVuelto(vueltoCalculado);
        } else {
            venta.setVuelto(BigDecimal.ZERO);
        }

        Venta ventaGuardada = ventaRepository.save(venta);

        BigDecimal nuevoSaldo = turnoActivo.getMontoFinalSistema().add(ventaGuardada.getMontoTotal());
        turnoActivo.setMontoFinalSistema(nuevoSaldo);
        turnoCajaRepository.save(turnoActivo);

        return ventaGuardada;
    }
}