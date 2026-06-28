package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Calidad;

import java.util.List;

@Repository
public interface CalidadRepository extends JpaRepository<Calidad, Integer> {

    /**
     * Buscar por descripción (útil para búsqueda)
     */
    List<Calidad> findByDescripcionContainingIgnoreCase(String descripcion);

    /**
     * Contar cuántos productos están asociados a esta calidad
     * (útil para estadísticas)
     */
    /** long countByProductos_IdProducto(String idProducto); // Si quieres contar productos por calidad */

    /**
     * Método recomendado para contar productos asociados a una calidad
     */
    long countByIdCalidadProducto(Integer idCalidadProducto);

}