package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Usuario;
import pe.edu.unasam.salesapp.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    //se utiliza para el login
//    public Usuario autenticar(String username, String password) {
//        Optional<Usuario> oUsuario = usuarioRepository.findByUser(username);
//
//        //si el usuario existe y la contraseña
//        if (oUsuario.isPresent() && oUsuario.get().getPassword().equals(password)) {
//            return oUsuario.get();
//        }
//        return null;
//    }

    // Inyectamos el motor de encriptación que creamos en el Paso 2
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // --- MAGIA 1: ENCRIPTAR AL GUARDAR ---
    public void guardarUsuario(Usuario usuario) {
        // Si el usuario escribió una contraseña en el formulario (es nuevo o la está cambiando)
        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            // Encriptamos la contraseña
            String hash = passwordEncoder.encode(usuario.getPassword());
            usuario.setPassword(hash);
        } else {
            // Si la contraseña viene vacía (solo está editando el nombre o rol)
            // Recuperamos la contraseña encriptada vieja de la BD para no borrarla
            if (usuario.getIdUsuario() != null) {
                Usuario usuarioDB = usuarioRepository.findById(usuario.getIdUsuario()).orElse(null);
                if (usuarioDB != null) {
                    usuario.setPassword(usuarioDB.getPassword());
                }
            }
        }
        usuarioRepository.save(usuario);
    }

    // --- MAGIA 2: VERIFICAR AL INICIAR SESIÓN ---
    public Usuario autenticar(String username, String rawPassword) {
        // 1. Buscamos si el usuario existe en la base de datos
        Usuario usuario = usuarioRepository.findByUser(username);

        // 2. Si existe, comprobamos si la contraseña plana coincide con el Hash de la BD
        if (usuario != null && passwordEncoder.matches(rawPassword, usuario.getPassword())) {
            return usuario; // Login exitoso
        }

        return null; // Login fallido (no existe o contraseña incorrecta)
    }

    public void eliminarUsuario(Integer id) {
        usuarioRepository.deleteById(id);
    }

}