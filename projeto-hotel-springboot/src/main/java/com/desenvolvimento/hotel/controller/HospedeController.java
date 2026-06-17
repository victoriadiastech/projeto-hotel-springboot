package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.Hospede;
import com.desenvolvimento.hotel.model.Reserva;
import com.desenvolvimento.hotel.model.StatusReserva;
import com.desenvolvimento.hotel.repository.HospedeRepository;
import com.desenvolvimento.hotel.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/hospedes")
public class HospedeController {
    private final HospedeRepository hospedeRepository;
    private final ReservaRepository reservaRepository;

    public HospedeController(HospedeRepository hospedeRepository, ReservaRepository reservaRepository) {
        this.hospedeRepository = hospedeRepository;
        this.reservaRepository = reservaRepository;
    }

    @GetMapping
    public String listar(HttpSession session, Model model, @RequestParam(required = false) String pesquisa) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        List<Hospede> hospedes;
        if (pesquisa != null && !pesquisa.trim().isEmpty()) {
            String termo = pesquisa.trim();
            hospedes = hospedeRepository
                    .findByNomeContainingIgnoreCaseOrSobrenomeContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByIdDesc(
                            termo, termo, termo
                    );
        } else {
            hospedes = hospedeRepository.findAllByOrderByIdDesc();
        }

        model.addAttribute("hospedes", hospedes);
        model.addAttribute("pesquisa", pesquisa);
        return "hospedes-lista";
    }

    @GetMapping("/novo")
    public String novo(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("hospede", new Hospede());
        return "hospedes-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Hospede hospede, RedirectAttributes redirectAttributes) {
        if (hospede.getId() != null) {
            Hospede hospedeAtual = hospedeRepository.findById(hospede.getId()).orElseThrow();
            boolean tentandoInativar = hospedeAtual.isAtivo() && !hospede.isAtivo();
            if (tentandoInativar && !podeInativar(hospede.getId())) {
                redirectAttributes.addFlashAttribute("erro", "Não é possível inativar este hóspede, pois ele possui reserva pendente, confirmada ou em check-in. A inativação só é permitida após check-out ou cancelamento da reserva.");
                return "redirect:/hospedes/editar/" + hospede.getId();
            }
        }
        hospedeRepository.save(hospede);
        redirectAttributes.addFlashAttribute("sucesso", "Hóspede salvo com sucesso.");
        return "redirect:/hospedes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        Hospede hospede = hospedeRepository.findById(id).orElseThrow();
        model.addAttribute("hospede", hospede);
        return "hospedes-form";
    }

    @GetMapping("/inativar/{id}")
    public String inativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Hospede hospede = hospedeRepository.findById(id).orElseThrow();
        if (!podeInativar(id)) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível inativar este hóspede, pois ele possui reserva pendente, confirmada ou em check-in. A inativação só é permitida após check-out ou cancelamento da reserva.");
            return "redirect:/hospedes";
        }
        hospede.setAtivo(false);
        hospedeRepository.save(hospede);
        redirectAttributes.addFlashAttribute("sucesso", "Hóspede inativado com sucesso.");
        return "redirect:/hospedes";
    }

    @GetMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Hospede hospede = hospedeRepository.findById(id).orElseThrow();
        hospede.setAtivo(true);
        hospedeRepository.save(hospede);
        redirectAttributes.addFlashAttribute("sucesso", "Hóspede ativado com sucesso.");
        return "redirect:/hospedes";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("erro", "Para manter o histórico do sistema, utilize a opção Inativar em vez de excluir o hóspede.");
        return "redirect:/hospedes";
    }

    private boolean podeInativar(Long hospedeId) {
        List<Reserva> reservas = reservaRepository.findByHospedeId(hospedeId);
        return reservas.stream().allMatch(reserva ->
                reserva.getStatus() == StatusReserva.CHECKOUT || reserva.getStatus() == StatusReserva.CANCELADA
        );
    }
}
