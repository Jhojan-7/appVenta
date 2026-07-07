package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Categoria;
import pe.edu.unasam.salesapp.services.CategoriaService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

@Controller
@RequiredArgsConstructor
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public String listar(Model model) {
        categoriaService.poblarModelFormulario(model, new Categoria(), null);
        return "categorias";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Categoria categoria = categoriaService.buscarPorId(id).orElseGet(Categoria::new);
        categoriaService.poblarModelFormulario(model, categoria, id);
        return "categorias";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/categorias";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes ra) {
        ResultadoOperacion resultado = categoriaService.registrar(categoria);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/categorias";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id, @ModelAttribute Categoria categoria, RedirectAttributes ra) {
        ResultadoOperacion resultado = categoriaService.actualizar(id, categoria);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/categorias";
    }
}