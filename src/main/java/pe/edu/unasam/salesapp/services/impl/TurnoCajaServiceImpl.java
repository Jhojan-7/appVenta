package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.Caja;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Colaborador;
import pe.edu.unasam.salesapp.repository.CajaRepository;
import pe.edu.unasam.salesapp.repository.TurnoCajaRepository;
import pe.edu.unasam.salesapp.services.TurnoCajaService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TurnoCajaServiceImpl implements TurnoCajaService {

    @Autowired
    private TurnoCajaRepository turnoCajaRepository;

    @Autowired
    private CajaRepository cajaRepository;

    @Override
    public Optional<TurnoCaja> obtenerTurnoActivo() {
        return turnoCajaRepository.findTurnoActivo();
    }

    @Override
    @Transactional
    public TurnoCaja aperturarTurno(Integer idCaja, BigDecimal montoInicial, Integer idColaborador) {
        Caja caja = cajaRepository.findById(idCaja)
                .orElseThrow(() -> new RuntimeException("La Caja seleccionada no existe."));

        TurnoCaja nuevoTurno = new TurnoCaja();
        nuevoTurno.setCaja(caja);
        nuevoTurno.setMontoInicial(montoInicial);
        nuevoTurno.setMontoFinalSistema(montoInicial); // Inicializa el saldo del sistema con la base
        nuevoTurno.setFechaApertura(LocalDateTime.now());

        // Mock relacional para Colaborador
        Colaborador col = new Colaborador();
        col.setIdColaborador(idColaborador);
        nuevoTurno.setColaborador(col);

        return turnoCajaRepository.save(nuevoTurno);
    }

    @Override
    @Transactional
    public TurnoCaja cerrarTurno(BigDecimal montoFisico, String justificacion) {
        TurnoCaja turnoActivo = turnoCajaRepository.findTurnoActivo()
                .orElseThrow(() -> new RuntimeException("No existe ningún turno abierto actualmente."));

        turnoActivo.setMontoFinal(montoFisico);
        turnoActivo.setFechaCierre(LocalDateTime.now());

        // CORRECCIÓN: Restar usando objetos BigDecimal
        BigDecimal diferencia = montoFisico.subtract(turnoActivo.getMontoFinalSistema());
        turnoActivo.setDiferenciaArqueo(diferencia);

        return turnoCajaRepository.save(turnoActivo);
    }

}

