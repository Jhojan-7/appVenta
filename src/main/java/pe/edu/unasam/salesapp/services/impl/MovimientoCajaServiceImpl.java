package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.repository.MovimientoCajaRepository;
import pe.edu.unasam.salesapp.repository.TurnoCajaRepository;
import pe.edu.unasam.salesapp.services.MovimientoCajaService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimientoCajaServiceImpl implements MovimientoCajaService {

    @Autowired
    private MovimientoCajaRepository movimientoRepository; // Nombre exacto de tu repositorio

    @Autowired
    private TurnoCajaRepository turnoCajaRepository;

    @Override
    public List<MovimientoCaja> listarMovimientosPorTurno(Integer idTurno) {
        return movimientoRepository.findByTurnoCaja_IdTurnosCajaOrderByFechaDesc(idTurno);
    }

    @Override
    @Transactional
    public void registrarMovimiento(MovimientoCaja movimiento) {
        // 1. Validamos que exista un turno abierto en el sistema
        TurnoCaja turnoActivo = turnoCajaRepository.findTurnoActivo()
                .orElseThrow(() -> new RuntimeException("Debe aperturar un turno antes de registrar movimientos."));

        movimiento.setTurnoCaja(turnoActivo);
        movimiento.setFecha(LocalDateTime.now());

        BigDecimal saldoActual = turnoActivo.getMontoFinalSistema();
        if (saldoActual == null) {
            saldoActual = BigDecimal.ZERO;
        }

        // 2. Lógica de validación y cálculo con BigDecimal
        if ("EGRESO".equalsIgnoreCase(movimiento.getTipoMovimiento())) {

            // BLINDAJE: Si el monto a retirar supera el saldo real de la caja
            if (saldoActual.compareTo(movimiento.getMonto()) < 0) {
                throw new RuntimeException("SALDO INSUFICIENTE: Intenta retirar S/ " + movimiento.getMonto() +
                        ", pero la caja solo cuenta con S/ " + saldoActual);
            }

            BigDecimal nuevoSaldo = saldoActual.subtract(movimiento.getMonto());
            turnoActivo.setMontoFinalSistema(nuevoSaldo);

        } else if ("INGRESO".equalsIgnoreCase(movimiento.getTipoMovimiento())) {
            BigDecimal nuevoSaldo = saldoActual.add(movimiento.getMonto());
            turnoActivo.setMontoFinalSistema(nuevoSaldo);
        }

        // 3. Guardamos los cambios de forma segura
        turnoCajaRepository.save(turnoActivo);
        movimientoRepository.save(movimiento);
    }
}