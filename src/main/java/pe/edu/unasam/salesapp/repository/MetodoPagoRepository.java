package pe.edu.unasam.salesapp.repository;

import pe.edu.unasam.salesapp.entities.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.MetodoPago;
import java.util.List;

@Repository
public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {
    // Hereda findAll(), findById(), etc. para cargar el combo de métodos de pago

    // Consulta nativa cruzando con la tabla ventas según tu db_cristian.sql
    @Query(value = "SELECT mp.id_metodo_pago, mp.descripcion, COUNT(v.id_venta) AS cantidad " +
            "FROM metodo_pagos mp " +
            "LEFT JOIN ventas v ON v.fk_id_metodo_pago = mp.id_metodo_pago " +
            "GROUP BY mp.id_metodo_pago, mp.descripcion", nativeQuery = true)
    List<Object[]> findAllWithVentasCount();
}