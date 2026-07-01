package pe.edu.unasam.salesapp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.edu.unasam.salesapp.entities.Usuario;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String rutaActual = request.getRequestURI();
        HttpSession session = request.getSession(false); // false para no crear una sesión nueva si no existe

        // 1. Verificar si hay sesión
        Usuario datosUsuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogueado") : null;

        if (datosUsuario == null) {
            response.sendRedirect("/login");
            return false;
        }

        String rol = datosUsuario.getRol();

        // 2. REGLA ESTRICTA PARA CAJEROS
        if ("Cajero".equals(rol)) {
            // Si el cajero intenta entrar a CUALQUIER ruta que tenga "/dueno", "/usuarios", "/reportes", "/proveedores", "/colaboradores"
            if (rutaActual.contains("/dueno") ||
                    rutaActual.startsWith("/usuarios") ||
                    rutaActual.startsWith("/reportes") ||
                    rutaActual.startsWith("/proveedores") ||
                    rutaActual.startsWith("/colaboradores")) {

                // Lo pateamos de vuelta a su dashboard sin contemplaciones
                response.sendRedirect("/dashboard/cajero");
                return false;
            }
        }

        // 3. REGLA ESTRICTA PARA VENDEDORES (Opcional, si tienes este rol)
//        if ("Vendedor".equals(rol)) {
//            // Bloqueamos las mismas áreas sensibles que al cajero, más la caja si aplica
//            if (rutaActual.contains("/dueno") ||
//                    rutaActual.startsWith("/usuarios") ||
//                    rutaActual.startsWith("/reportes") ||
//                    rutaActual.startsWith("/caja") ||
//                    rutaActual.startsWith("/proveedores")) {
//
//                response.sendRedirect("/dashboard/vendedor");
//                return false;
//            }
//        }

        // 4. REGLA PARA EL DUEÑO/ADMINISTRADOR
        // (Los dueños pueden ver todo, así que no necesitan bloqueos,
        // pero evitamos que entren a los dashboards específicos de empleados si no es necesario)
        if ("Dueño".equals(rol) || "Administrador".equals(rol)) {
            if (rutaActual.equals("/dashboard/cajero") || rutaActual.equals("/dashboard/vendedor")) {
                response.sendRedirect("/dashboard/dueno");
                return false;
            }
        }

        // Si la ruta es válida para su rol, le permitimos pasar
        return true;
    }
}