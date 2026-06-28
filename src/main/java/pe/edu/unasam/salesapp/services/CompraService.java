package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Compra;

import java.util.List;
import java.util.Optional;

public interface CompraService {

    List<Compra> listarTodas();

    Optional<Compra> buscarPorId(Integer id);

    Compra guardar(Compra compra);

    void eliminar(Integer id);

    Double sumarMontoTotal();

    Double sumarIgv();

    /** Long contarProveedores();*/
}