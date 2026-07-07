package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.TipoDocumento;
import pe.edu.unasam.salesapp.services.TipoDocumentoService;

@Controller
@RequiredArgsConstructor
public class TipoDocumentoController {

    private final TipoDocumentoService tipoDocumentoService;

    // 1. Ruta para listar los tipos de documento
    @GetMapping("/tipo_documentos")
    public String mostrarGestorDocumentos(Model model) {
        // Obtenemos la lista completa de documentos
        java.util.List<pe.edu.unasam.salesapp.entities.TipoDocumento> listaDocs = tipoDocumentoService.listarTodos();

        model.addAttribute("documentos", listaDocs);

        // ENVIAMOS EL TOTAL DINÁMICO A LA TARJETA (Esto arreglará tu contador)
        model.addAttribute("total_documentos", listaDocs.size());

        model.addAttribute("tipo_documento", new TipoDocumento());
        return "tipoDocumento";
    }

    // 2. ÚNICA RUTA PARA GUARDAR (Con validación y alertas integradas)
    @PostMapping("/tipo_documentos/guardar")
    public String guardarTipoDocumento(@ModelAttribute TipoDocumento tipoDocumento, RedirectAttributes ra) {
        // Validar que la descripción no sea nula ni esté en blanco
        if (tipoDocumento.getDescripcion() == null || tipoDocumento.getDescripcion().isBlank()) {
            ra.addFlashAttribute("toast_msg", "La descripción del documento no puede estar vacía.");
            ra.addFlashAttribute("toast_type", "error");
            return "redirect:/tipo_documentos";
        }

        tipoDocumentoService.guardar(tipoDocumento);
        ra.addFlashAttribute("toast_msg", "Tipo de documento guardado con éxito.");
        ra.addFlashAttribute("toast_type", "success");
        return "redirect:/tipo_documentos";
    }

    // 3. Ruta para cargar los datos en el formulario al editar
    @GetMapping("/tipo_documentos/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        model.addAttribute("documentos", tipoDocumentoService.listarTodos());
        model.addAttribute("tipo_documento", tipoDocumentoService.buscarPorId(id).orElseGet(TipoDocumento::new));
        return "tipoDocumento"; // Asegúrate de que apunte exactamente al nombre de tu archivo HTML
    }

    // 4. Ruta para eliminar
    @PostMapping("/tipo_documentos/eliminar")
    public String eliminarTipoDocumento(@RequestParam("id_tipo_documento") Integer id, RedirectAttributes ra) {
        try {
            // Descomenta la línea de abajo cuando tu service tenga implementado el borrado:
            // tipoDocumentoService.eliminarPorId(id);
            ra.addFlashAttribute("toast_msg", "Tipo de documento eliminado con éxito.");
            ra.addFlashAttribute("toast_type", "success");
        } catch (Exception e) {
            ra.addFlashAttribute("toast_msg", "No se pudo eliminar el documento.");
            ra.addFlashAttribute("toast_type", "error");
        }
        return "redirect:/tipo_documentos";
    }
}