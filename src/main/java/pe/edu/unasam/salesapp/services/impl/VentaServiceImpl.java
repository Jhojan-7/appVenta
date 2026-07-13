package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;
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
    private ClientesService clientesService;

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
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

        return ventaRepository.save(venta);
    }
}