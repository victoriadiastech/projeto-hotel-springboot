package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.Quarto;
import com.desenvolvimento.hotel.model.StatusQuarto;
import com.desenvolvimento.hotel.model.StatusReserva;
import com.desenvolvimento.hotel.repository.CategoriaRepository;
import com.desenvolvimento.hotel.repository.QuartoRepository;
import com.desenvolvimento.hotel.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/quartos")
public class QuartoController {
    private final QuartoRepository quartoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ReservaRepository reservaRepository;

    private static final List<StatusReserva> STATUS_RESERVAS_ATIVAS = List.of(
            StatusReserva.PENDENTE,
            StatusReserva.CONFIRMADA,
            StatusReserva.CHECKIN
    );

    public QuartoController(QuartoRepository quartoRepository,
                            CategoriaRepository categoriaRepository,
                            ReservaRepository reservaRepository) {
        this.quartoRepository = quartoRepository;
        this.categoriaRepository = categoriaRepository;
        this.reservaRepository = reservaRepository;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("quartos", quartoRepository.findAll());
        return "quartos-lista";
    }

    @GetMapping("/novo")
    public String novo(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("quarto", new Quarto());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("statusQuarto", StatusQuarto.values());
        return "quartos-form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @RequestParam String numero,
                         @RequestParam(required = false) String descricao,
                         @RequestParam Long categoriaId,
                         @RequestParam StatusQuarto status,
                         RedirectAttributes redirectAttributes) {
        Quarto quarto = id == null ? new Quarto() : quartoRepository.findById(id).orElse(new Quarto());

        if (id != null && existeReservaAtiva(id) && status == StatusQuarto.MANUTENCAO) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível colocar este quarto em manutenção, pois ele possui reserva ativa ou check-in em andamento.");
            return "redirect:/quartos/editar/" + id;
        }

        quarto.setNumero(numero);
        quarto.setDescricao(descricao);
        quarto.setCategoria(categoriaRepository.findById(categoriaId).orElseThrow());
        quarto.setStatus(status);
        quartoRepository.save(quarto);
        redirectAttributes.addFlashAttribute("sucesso", "Quarto salvo com sucesso.");
        return "redirect:/quartos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("quarto", quartoRepository.findById(id).orElseThrow());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("statusQuarto", StatusQuarto.values());
        return "quartos-form";
    }

    @GetMapping("/manutencao/{id}")
    public String manutencao(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Quarto quarto = quartoRepository.findById(id).orElseThrow();
        if (quarto.getStatus() == StatusQuarto.MANUTENCAO) {
            quarto.setStatus(StatusQuarto.DISPONIVEL);
            quartoRepository.save(quarto);
            redirectAttributes.addFlashAttribute("sucesso", "Quarto retirado da manutenção e marcado como disponível.");
            return "redirect:/quartos";
        }

        if (existeReservaAtiva(id)) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível colocar este quarto em manutenção, pois ele possui reserva pendente, confirmada ou em check-in.");
            return "redirect:/quartos";
        }

        quarto.setStatus(StatusQuarto.MANUTENCAO);
        quartoRepository.save(quarto);
        redirectAttributes.addFlashAttribute("sucesso", "Quarto colocado em manutenção.");
        return "redirect:/quartos";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (reservaRepository.existsByQuartoId(id)) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível excluir este quarto, pois existem reservas vinculadas a ele. Use manutenção quando o quarto não puder ser reservado.");
            return "redirect:/quartos";
        }
        quartoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("sucesso", "Quarto excluído com sucesso.");
        return "redirect:/quartos";
    }

    private boolean existeReservaAtiva(Long quartoId) {
        return reservaRepository.existsByQuartoIdAndStatusIn(quartoId, STATUS_RESERVAS_ATIVAS);
    }
}
