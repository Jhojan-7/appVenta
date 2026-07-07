package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.DetalleCompra;

import java.util.List;
import java.util.Optional;

public interface DetalleCompraService {

    List<DetalleCompra> listarTodos();

    List<DetalleCompra> listarPorCompra(Integer idCompra);

    Optional<DetalleCompra> buscarPorId(Integer id);

    DetalleCompra guardar(DetalleCompra detalle);

    void eliminar(Integer id);

    /**
     * Elimina todos los detalles de una compra (útil al actualizar)
     */
    void eliminarPorCompra(Integer idCompra);

    /**
     * Guarda una lista completa de detalles (transaccional)
     */
    List<DetalleCompra> guardarTodos(List<DetalleCompra> detalles);
}