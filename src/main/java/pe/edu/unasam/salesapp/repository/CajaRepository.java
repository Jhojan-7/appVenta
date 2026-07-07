package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Caja;

@Repository
public interface CajaRepository extends JpaRepository<Caja, Integer> {
    // Para cargar los combobox de cajas habilitadas
}