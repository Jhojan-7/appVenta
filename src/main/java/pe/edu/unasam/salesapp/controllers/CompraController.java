package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Compra;
import pe.edu.unasam.salesapp.services.CompraService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

@Controller
@RequiredArgsConstructor
@RequestMapping("/compras")
public class CompraController {

    private final CompraService compraService;

    @GetMapping
    public String listar(Model model) {
        compraService.poblarModelFormulario(model, new Compra(), null);
        return "compras";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Compra compra = compraService.buscarPorId(id).orElseGet(Compra::new);
        compraService.poblarModelFormulario(model, compra, id);
        return "compras";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Compra compra, RedirectAttributes ra) {
        ResultadoOperacion resultado = compraService.registrar(compra);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/compras";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id, @ModelAttribute Compra compra, RedirectAttributes ra) {
        ResultadoOperacion resultado = compraService.actualizar(id, compra);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/compras";
    }
}