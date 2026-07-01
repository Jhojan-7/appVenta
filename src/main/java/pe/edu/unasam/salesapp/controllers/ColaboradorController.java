package pe.edu.unasam.salesapp.controllers;
import pe.edu.unasam.salesapp.entities.Colaborador;
import pe.edu.unasam.salesapp.services.CargosService;
import pe.edu.unasam.salesapp.services.ColaboradorService;
import pe.edu.unasam.salesapp.services.EstadosAsignacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
@Controller
@RequestMapping("/colaboradores")
public class ColaboradorController {
    private final ColaboradorService colaboradorService;
    private final CargosService cargosService;
    private final EstadosAsignacionService estadosAsignacionService;
    @Autowired
    public ColaboradorController(ColaboradorService colaboradorService,
                                 CargosService cargosService,
                                 EstadosAsignacionService estadosAsignacionService) {
        this.colaboradorService = colaboradorService;
        this.cargosService = cargosService;
        this.estadosAsignacionService = estadosAsignacionService;
    }
    /**
     * Lista todos los colaboradores (con opción de filtrado) y prepara el formulario de registro.
     */
    @GetMapping
    public String listarColaboradores(
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "type", required = false) String type,
            Model model) {

        List<Colaborador> lista;
        if (query != null && !query.trim().isEmpty()) {
            if ("dni".equalsIgnoreCase(type)) {
                lista = colaboradorService.buscarPorDni(query.trim());
            } else if ("apellido".equalsIgnoreCase(type)) {
                lista = colaboradorService.buscarPorApellido(query.trim());
            } else {
                lista = colaboradorService.listarTodos();
            }
        } else {
            lista = colaboradorService.listarTodos();
        }
        // Cargar listas necesarias para el modelo
        model.addAttribute("colaboradores", lista);
        model.addAttribute("cargos", cargosService.listarTodos());
        model.addAttribute("estados", estadosAsignacionService.listarTodos());

        // Si no se ha agregado previamente un colaborador (por ejemplo, en caso de error de validación)
        if (!model.containsAttribute("colaborador")) {
            model.addAttribute("colaborador", new Colaborador());
        }
        return "colaborador"; // Nombre del archivo HTML (colaborador.html)
    }
    /**
     * Carga los datos de un colaborador existente en el formulario para su edición.
     */
    @GetMapping("/editar/{id}")
    public String editarColaborador(@PathVariable("id") Integer id, Model model) {
        Colaborador colaborador = colaboradorService.buscarPorId(id);
        if (colaborador == null) {
            model.addAttribute("error", "El colaborador especificado no existe.");
            return "redirect:/colaborador";
        }
        // Poblamos el modelo con los datos del colaborador a editar para que se vinculen al formulario
        model.addAttribute("colaborador", colaborador);

        // También cargamos el resto de elementos para que la tabla y los selects sigan visualizándose
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        model.addAttribute("cargos", cargosService.listarTodos());
        model.addAttribute("estados", estadosAsignacionService.listarTodos());
        return "colaborador";
    }
    /**
     * Registra o modifica un colaborador y su correspondiente asignación activa.
     */
    @PostMapping("/guardar")
    public String guardarColaborador(
            @ModelAttribute("colaborador") Colaborador colaborador,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            // Validaciones básicas de negocio
            if (colaborador.getDni() == null || colaborador.getDni().length() != 8) {
                throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
            }
            if (colaborador.getCelular() == null || colaborador.getCelular().length() != 9) {
                throw new IllegalArgumentException("El celular debe tener exactamente 9 dígitos.");
            }
            if (colaborador.getCargo() == null || colaborador.getCargo().getIdCargo() == null) {
                throw new IllegalArgumentException("Debe seleccionar un cargo laboral válido.");
            }
            if (colaborador.getEstado() == null || colaborador.getEstado().getIdEstadoAsignacion() == null) {
                throw new IllegalArgumentException("Debe seleccionar un estado de asignación válido.");
            }
            colaboradorService.guardar(colaborador);
            redirectAttributes.addFlashAttribute("mensaje", "Colaborador guardado correctamente.");
            return "redirect:/colaborador";
        } catch (Exception e) {
            // En caso de error, volvemos a renderizar la vista inyectando el mensaje de error y recargando las listas
            model.addAttribute("error", e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado.");
            model.addAttribute("colaboradores", colaboradorService.listarTodos());
            model.addAttribute("cargos", cargosService.listarTodos());
            model.addAttribute("estados", estadosAsignacionService.listarTodos());
            return "colaborador";
        }
    }
}