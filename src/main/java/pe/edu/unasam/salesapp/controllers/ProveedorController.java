package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Proveedor;
import pe.edu.unasam.salesapp.entities.TipoDocumento;
import pe.edu.unasam.salesapp.repository.TipoDocumentoRepository;
import pe.edu.unasam.salesapp.services.ProveedorService;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    // Validator de Spring (LocalValidatorFactoryBean), autoconfigurado por Spring Boot.
    // Se usa para validar MANUALMENTE, en el momento correcto, en lugar de @Valid.
    @Autowired
    private Validator validator;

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

        return "proveedores";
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
        return "proveedores";
    }

    // Guardar (nuevo o edición)
    @PostMapping("/guardar")
    public String guardarProveedor(
            @ModelAttribute("proveedor") Proveedor proveedor,
            BindingResult result,
            @RequestParam(value = "tipoDocumento.idTipoDocumento", required = false) Integer idTipoDocumento,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (idTipoDocumento != null &&
                (proveedor.getTipoDocumento() == null ||
                        proveedor.getTipoDocumento().getIdTipoDocumento() == null)) {

            TipoDocumento td = new TipoDocumento();
            td.setIdTipoDocumento(idTipoDocumento);
            proveedor.setTipoDocumento(td);
        }
        validator.validate(proveedor, result);

        // Si existe un error global (@AssertTrue), lo convierte en error del campo numeroDoc
        if (result.hasGlobalErrors()) {
            String mensajeError = result.getGlobalError().getDefaultMessage();
            result.rejectValue("numeroDoc", "error.numeroDoc", mensajeError);
        }

        // Si existen errores, regresar a la misma vista
        if (result.hasErrors()) {
            model.addAttribute("listaProveedores", proveedorService.listarProveedores());
            model.addAttribute("listaTiposDocumento", tipoDocumentoRepository.findAll());
            return "proveedores";
        }

        boolean esNuevo = proveedor.getIdProveedor() == null;

        proveedorService.guardarProveedor(proveedor);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                esNuevo
                        ? "Proveedor registrado correctamente."
                        : "Proveedor actualizado correctamente."
        );

        return "redirect:/proveedores";
    }
}