package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Venta;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {
}