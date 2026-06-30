package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Proveedor;

import java.util.List;

public interface ProveedorService {

    List<Proveedor> listarProveedores();

    List<Proveedor> buscarProveedores(String texto);

    Proveedor buscarPorId(Integer id);

    void guardarProveedor(Proveedor proveedor);

    void eliminarProveedor(Integer id);
}