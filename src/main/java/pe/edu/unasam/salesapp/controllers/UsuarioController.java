package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.salesapp.entities.Usuario;
import pe.edu.unasam.salesapp.services.impl.UsuarioService;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // ruta para usuarios
    @GetMapping("/usuarios")
    public String mostrarGestorUsuarios(Model model) {
        model.addAttribute("listaUsuarios", usuarioService.listarUsuarios());
        return "registrarUsuario";
    }

    // ruta para guardar o actualizar
    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@ModelAttribute Usuario usuario) {
        usuarioService.guardarUsuario(usuario);
        return "redirect:/usuarios";
    }

    // ruta para eliminar
    @PostMapping("/usuarios/eliminar")
    public String eliminarUsuario(@RequestParam("id_usuario") Integer id) {
        usuarioService.eliminarUsuario(id);
        return "redirect:/usuarios";
    }
}