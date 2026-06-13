package pe.edu.unasam.salesapp.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Usuario;
import pe.edu.unasam.salesapp.repository.UsuarioRepository;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Usuario autenticar(String username, String password) {
        Optional<Usuario> oUsuario = usuarioRepository.findByUser(username);

        // Si el usuario existe y la contraseña coincide (en texto plano por ahora)
        if (oUsuario.isPresent() && oUsuario.get().getPassword().equals(password)) {
            return oUsuario.get();
        }
        return null;
    }
}