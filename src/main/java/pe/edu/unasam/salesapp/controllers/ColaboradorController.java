package pe.edu.unasam.salesapp.controllers;

import pe.edu.unasam.salesapp.entities.Colaborador;
import pe.edu.unasam.salesapp.services.CargosService;
import pe.edu.unasam.salesapp.services.ColaboradorService;
import pe.edu.unasam.salesapp.services.EstadosAsignacionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public String listarColaboradores(@RequestParam(value = "query", required = false) String query,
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

        model.addAttribute("colaboradores", lista);
        model.addAttribute("cargos", cargosService.listarTodos());
        model.addAttribute("estados", estadosAsignacionService.listarTodos());
        if (!model.containsAttribute("colaborador")) {
            model.addAttribute("colaborador", new Colaborador());
        }
        return "colaborador";
    }

    @PostMapping("/guardar")
    public String guardarColaborador(@ModelAttribute("colaborador") Colaborador colaborador,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        try {
            colaboradorService.guardar(colaborador);
            redirectAttributes.addFlashAttribute("mensajeExito", "Colaborador procesado correctamente.");
            return "redirect:/colaboradores";
        } catch (IllegalArgumentException ex) {
            cargarDatosFormulario(model, colaborador);
            model.addAttribute("mensajeError", ex.getMessage());
            return "colaborador";
        } catch (DataIntegrityViolationException ex) {
            cargarDatosFormulario(model, colaborador);
            model.addAttribute("mensajeError", "No se puede guardar porque el DNI ya se encuentra registrado.");
            return "colaborador";
        }
    }

    private void cargarDatosFormulario(Model model, Colaborador colaborador) {
        model.addAttribute("colaborador", colaborador);
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        model.addAttribute("cargos", cargosService.listarTodos());
        model.addAttribute("estados", estadosAsignacionService.listarTodos());
    }

    @GetMapping("/editar/{id}")
    public String editarColaborador(@PathVariable("id") Integer id, Model model) {
        Colaborador colaborador = colaboradorService.buscarPorId(id);

        if (colaborador == null) {
            return "redirect:/colaboradores";
        }

        if (colaborador.getAsignaciones() != null && !colaborador.getAsignaciones().isEmpty()) {
            var asignacion = colaborador.getAsignaciones().get(0);
            if (asignacion != null && asignacion.getFechaIngreso() != null) {
                colaborador.setFechaIngreso(asignacion.getFechaIngreso());
            }
        }

        model.addAttribute("colaborador", colaborador);
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        model.addAttribute("cargos", cargosService.listarTodos());
        model.addAttribute("estados", estadosAsignacionService.listarTodos());

        return "colaborador";
    }

    @GetMapping("/verificarDni")
    @ResponseBody
    public boolean verificarDni(@RequestParam String dni) {
        return !colaboradorService.buscarPorDni(dni).isEmpty();
    }
}