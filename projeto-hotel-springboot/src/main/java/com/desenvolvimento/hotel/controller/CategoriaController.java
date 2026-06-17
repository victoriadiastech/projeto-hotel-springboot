package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.Categoria;
import com.desenvolvimento.hotel.repository.CategoriaRepository;
import com.desenvolvimento.hotel.repository.QuartoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaRepository categoriaRepository;
    private final QuartoRepository quartoRepository;

    public CategoriaController(CategoriaRepository categoriaRepository, QuartoRepository quartoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.quartoRepository = quartoRepository;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "categorias-lista";
    }

    @GetMapping("/novo")
    public String novo(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("categoria", new Categoria());
        return "categorias-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Categoria categoria, RedirectAttributes redirectAttributes) {
        categoriaRepository.save(categoria);
        redirectAttributes.addFlashAttribute("sucesso", "Categoria salva com sucesso.");
        return "redirect:/categorias";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("categoria", categoriaRepository.findById(id).orElseThrow());
        return "categorias-form";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (quartoRepository.countByCategoriaId(id) > 0) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível excluir esta categoria, pois existem quartos vinculados a ela.");
            return "redirect:/categorias";
        }
        categoriaRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("sucesso", "Categoria excluída com sucesso.");
        return "redirect:/categorias";
    }
}
