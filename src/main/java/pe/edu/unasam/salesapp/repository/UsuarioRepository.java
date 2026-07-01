package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Usuario;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Busca al usuario por su string en el campo 'user'
    //Optional<Usuario> findByUser(String user);

    // Spring crea automáticamente la consulta SQL: SELECT * FROM usuarios WHERE user = ? AND password = ?
    Usuario findByUser(String user);
}