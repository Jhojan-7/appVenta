package pe.edu.unasam.salesapp.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Usuario;
import pe.edu.unasam.salesapp.services.UsuarioService;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    // 1. Mostrar la pantalla de Login
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login"; // Devuelve la vista login.html
    }

    // 2. Procesar el formulario de forma monolítica
    @PostMapping("/login")
    public String procesarLogin(@RequestParam("username") String username,
                                @RequestParam("password") String password,
                                @RequestParam("role") String role,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        // Validar credenciales
        Usuario usuario = usuarioService.autenticar(username, password);

        if (usuario != null) {
            String rolDb = usuario.getRol();

            // Validación cruzada de rol
            if (rolDb.equals(role) || (rolDb.equals("Administrador") && role.equals("Dueño"))) {

                // Guardar usuario en la sesión del servidor (Reemplaza a sessionStorage)
                session.setAttribute("usuarioLogueado", usuario);

                // Redireccionar según el rol
                if (rolDb.equals("Dueño") || rolDb.equals("Administrador")) {
                    return "redirect:/dashboard/dueno";
                } else if (rolDb.equals("Cajero")) {
                    return "redirect:/dashboard/cajero";
                } else if (rolDb.equals("Vendedor")) {
                    return "redirect:/dashboard/vendedor";
                } else {
                    redirectAttributes.addFlashAttribute("error", "Rol no reconocido por el sistema.");
                    return "redirect:/login";
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "El usuario no cuenta con el rol de: " + role);
                return "redirect:/login";
            }
        } else {
            // Credenciales incorrectas
            redirectAttributes.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
            return "redirect:/login";
        }
    }

    // 3. Cerrar sesión
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Destruir la sesión en el servidor
        return "redirect:/login";
    }
}