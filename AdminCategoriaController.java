package com.example.huellas.controller;

import com.example.huellas.modelo.Categoria;
import com.example.huellas.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administracion/categorias")
public class AdminCategoriaController {

    private final CategoriaService categoriaService;

    public AdminCategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("categoria")) {
            model.addAttribute("categoria", new Categoria());
        }
        model.addAttribute("categorias", categoriaService.listar());
        return "administracion-categorias";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Categoria categoria = categoriaService.buscarPorId(id);
        if (categoria == null) {
            redirect.addFlashAttribute("error", "La categoría no existe.");
            return "redirect:/administracion/categorias";
        }
        model.addAttribute("categoria", categoria);
        model.addAttribute("categorias", categoriaService.listar());
        return "administracion-categorias";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("categoria") Categoria categoria,
                          BindingResult resultado, Model model, RedirectAttributes redirect) {
        if (!resultado.hasErrors() && categoriaService.nombreEnUso(categoria.getNombre(), categoria.getIdCategoria())) {
            resultado.rejectValue("nombre", "nombre.duplicado", "Ya existe una categoría con ese nombre.");
        }
        if (resultado.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listar());
            return "administracion-categorias";
        }
        boolean nueva = categoria.getIdCategoria() == null;
        categoriaService.guardar(categoria);
        redirect.addFlashAttribute("mensaje", nueva ? "Categoría registrada correctamente." : "Categoría actualizada correctamente.");
        return "redirect:/administracion/categorias";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            categoriaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Categoría eliminada.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "No se puede eliminar: hay servicios que usan esta categoría.");
        }
        return "redirect:/administracion/categorias";
    }
}
