package pe.edu.unasam.salesapp.services;

import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Compra;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CompraService {

    List<Compra> listarTodas();

    Optional<Compra> buscarPorId(Integer id);

    void eliminar(Integer id);

    void poblarModelFormulario(Model model, Compra compra, Integer idEditando);

    ResultadoOperacion registrar(Compra compra);

    ResultadoOperacion actualizar(Integer id, Compra compra);

    // ==================== ESTADÍSTICAS ====================

    BigDecimal sumarMontoTotal();

    BigDecimal sumarIgv();

    Long contarProveedores();
}