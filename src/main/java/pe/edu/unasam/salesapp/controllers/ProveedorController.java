package pe.edu.unasam.salesapp.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Proveedor;
import pe.edu.unasam.salesapp.repository.TipoDocumentoRepository;
import pe.edu.unasam.salesapp.services.ProveedorService;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    // Lista + búsqueda
    @GetMapping
    public String mostrarGestorProveedores(
            @RequestParam(required = false) String buscar,
            Model model) {

        if (buscar != null && !buscar.isBlank()) {
            model.addAttribute("listaProveedores", proveedorService.buscarProveedores(buscar));
        } else {
            model.addAttribute("listaProveedores", proveedorService.listarProveedores());
        }

        model.addAttribute("buscar", buscar);
        model.addAttribute("listaTiposDocumento", tipoDocumentoRepository.findAll());

        if (!model.containsAttribute("proveedor")) {
            model.addAttribute("proveedor", new Proveedor());
        }

        return "proveedores/proveedores";
    }

    // Cargar proveedor en el formulario para editar (sin cambiar de página)
    @GetMapping("/editar/{id}")
    public String editarProveedor(@PathVariable Integer id, Model model) {
        Proveedor proveedor = proveedorService.buscarPorId(id);
        if (proveedor == null) {
            proveedor = new Proveedor();
        }
        model.addAttribute("proveedor", proveedor);
        model.addAttribute("listaProveedores", proveedorService.listarProveedores());
        model.addAttribute("listaTiposDocumento", tipoDocumentoRepository.findAll());
        return "proveedores/proveedores";
    }

    // Guardar (nuevo o edición)
    @PostMapping("/guardar")
    public String guardarProveedor(
            @Valid @ModelAttribute("proveedor") Proveedor proveedor,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("listaProveedores", proveedorService.listarProveedores());
            model.addAttribute("listaTiposDocumento", tipoDocumentoRepository.findAll());
            model.addAttribute("error", "Revisa los campos marcados en rojo.");
            return "proveedores/proveedores";
        }

        boolean esNuevo = proveedor.getIdProveedor() == null;
        proveedorService.guardarProveedor(proveedor);

        redirectAttributes.addFlashAttribute("mensaje",
                esNuevo ? "Proveedor registrado correctamente." : "Proveedor actualizado correctamente.");
        return "redirect:/proveedores";
    }

    // Eliminar
    @PostMapping("/eliminar")
    public String eliminarProveedor(@RequestParam("id_proveedor") Integer id,
                                    RedirectAttributes redirectAttributes) {
        try {
            proveedorService.eliminarProveedor(id);
            redirectAttributes.addFlashAttribute("mensaje", "Proveedor eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "No se pudo eliminar: el proveedor tiene compras registradas.");
        }
        return "redirect:/proveedores";
    }
}