package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Usuario;
import java.util.List;

public interface UsuarioService {

    List<Usuario> listarUsuarios();

    void guardarUsuario(Usuario usuario);

    Usuario autenticar(String username, String rawPassword);

    void eliminarUsuario(Integer id);
}