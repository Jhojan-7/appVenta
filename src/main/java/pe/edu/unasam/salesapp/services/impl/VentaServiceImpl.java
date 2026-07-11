package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;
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

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private TurnoCajaRepository turnoCajaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ClientesService clientesService;

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentasPorTurno(Integer idTurnosCaja) {
        return ventaRepository.findByTurnoCaja_IdTurnosCajaOrderByFechaDesc(idTurnosCaja);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<Venta> buscarPorId(Integer idVenta) {
        return ventaRepository.findById(idVenta);
    }

    @Override
    @Transactional
    public Venta registrarVenta(Venta venta) {
        TurnoCaja turnoActivo = turnoCajaRepository.findTurnoActivo()
                .orElseThrow(() -> new RuntimeException("Operación Denegada: Debe abrir un turno de caja antes de registrar ventas."));

        venta.setTurnoCaja(turnoActivo);

        if (venta.getTipoComprobante() != null && "BOLETA_SIMPLE".equalsIgnoreCase(venta.getTipoComprobante().getNombre())) {
            List<Clientes> clientesDefecto = clientesService.buscarPorDocumento("00000000");
            if (clientesDefecto.isEmpty()) {
                throw new RuntimeException("Error de Configuración: No se encontró al cliente genérico '00000000' en la Base de Datos.");
            }
            venta.setCliente(clientesDefecto.get(0));
        }

        BigDecimal totalCalculado = BigDecimal.ZERO;

        if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
            for (pe.edu.unasam.salesapp.entities.DetalleVenta detalle : venta.getDetalles()) {
                detalle.setVenta(venta);

                // =========================================================================
                // NUEVA LÓGICA DE DESCUENTO DE STOCK
                // =========================================================================
                // 1. Extraemos el producto real de la Base de Datos
                Producto productoBD = productoRepository.findById(detalle.getProducto().getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Error: Producto no encontrado en la Base de Datos."));

                // 2. Validación de seguridad (Por si 2 cajeros venden lo mismo al mismo tiempo)
                if (productoBD.getStock() < detalle.getCantidad()) {
                    throw new RuntimeException("Stock insuficiente para: " + productoBD.getNombreProducto() + ". Stock actual: " + productoBD.getStock());
                }

                // 3. Descontamos el stock
                productoBD.setStock(productoBD.getStock() - detalle.getCantidad());

                // 4. Guardamos el producto actualizado
                productoRepository.save(productoBD);
                // =========================================================================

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
                throw new RuntimeException("Operación Denegada: El monto recibido es menor que el total de la venta.");
            }
            venta.setVuelto(vueltoCalculado);
        } else {
            venta.setVuelto(BigDecimal.ZERO);
        }

        // Actualizar dinero en el Turno de Caja
        BigDecimal montoActualSistema = turnoActivo.getMontoFinalSistema();
        if (montoActualSistema == null) {
            montoActualSistema = turnoActivo.getMontoInicial() != null ? turnoActivo.getMontoInicial() : BigDecimal.ZERO;
        }
        turnoActivo.setMontoFinalSistema(montoActualSistema.add(totalCalculado));
        turnoCajaRepository.save(turnoActivo);

        return ventaRepository.save(venta);
    }
}