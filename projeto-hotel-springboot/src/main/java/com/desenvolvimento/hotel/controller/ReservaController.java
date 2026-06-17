package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.Hospede;
import com.desenvolvimento.hotel.model.Quarto;
import com.desenvolvimento.hotel.model.Reserva;
import com.desenvolvimento.hotel.model.StatusQuarto;
import com.desenvolvimento.hotel.model.StatusReserva;
import com.desenvolvimento.hotel.repository.FormaPagamentoRepository;
import com.desenvolvimento.hotel.repository.HospedeRepository;
import com.desenvolvimento.hotel.repository.QuartoRepository;
import com.desenvolvimento.hotel.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaRepository reservaRepository;
    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;

    private static final List<StatusReserva> STATUS_RESERVAS_ATIVAS = List.of(
            StatusReserva.PENDENTE,
            StatusReserva.CONFIRMADA,
            StatusReserva.CHECKIN
    );

    public ReservaController(ReservaRepository reservaRepository,
                             HospedeRepository hospedeRepository,
                             QuartoRepository quartoRepository,
                             FormaPagamentoRepository formaPagamentoRepository) {
        this.reservaRepository = reservaRepository;
        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
        this.formaPagamentoRepository = formaPagamentoRepository;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("reservas", reservaRepository.findAll());
        return "reservas-lista";
    }

    @GetMapping("/nova")
    public String nova(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("reserva", new Reserva());
        carregarCombos(model);
        return "reservas-form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @RequestParam Long hospedeId,
                         @RequestParam Long quartoId,
                         @RequestParam Long formaPagamentoId,
                         @RequestParam LocalDate dataEntrada,
                         @RequestParam LocalDate dataSaida,
                         @RequestParam(required = false, defaultValue = "1") Integer parcelas,
                         @RequestParam StatusReserva status,
                         RedirectAttributes redirectAttributes) {

        Hospede hospede = hospedeRepository.findById(hospedeId).orElseThrow();
        Quarto quarto = quartoRepository.findById(quartoId).orElseThrow();
        StatusReserva statusReserva = status == null ? StatusReserva.PENDENTE : status;

        if (!hospede.isAtivo()) {
            return voltarFormularioReserva(id, redirectAttributes,
                    "Não é possível cadastrar reserva para hóspede inativo. Ative o hóspede antes de cadastrar uma nova reserva.");
        }

        if (dataEntrada == null || dataSaida == null || !dataSaida.isAfter(dataEntrada)) {
            return voltarFormularioReserva(id, redirectAttributes,
                    "A data final da reserva deve ser maior que a data inicial.");
        }

        boolean reservaAtiva = STATUS_RESERVAS_ATIVAS.contains(statusReserva);

        if (reservaAtiva && quarto.getStatus() == StatusQuarto.MANUTENCAO) {
            return voltarFormularioReserva(id, redirectAttributes,
                    "Não é possível reservar um quarto em manutenção.");
        }

        boolean conflito = reservaRepository.existeConflitoDePeriodo(
                quartoId,
                id,
                dataEntrada,
                dataSaida,
                STATUS_RESERVAS_ATIVAS
        );

        if (conflito && reservaAtiva) {
            return voltarFormularioReserva(id, redirectAttributes,
                    "Já existe uma reserva ativa para este quarto no período informado. Escolha outro quarto ou altere as datas.");
        }

        Reserva reserva = id == null ? new Reserva() : reservaRepository.findById(id).orElse(new Reserva());
        reserva.setHospede(hospede);
        reserva.setQuarto(quarto);
        reserva.setFormaPagamento(formaPagamentoRepository.findById(formaPagamentoId).orElseThrow());
        reserva.setDataEntrada(dataEntrada);
        reserva.setDataSaida(dataSaida);
        reserva.setParcelas(parcelas == null || parcelas < 1 ? 1 : parcelas);
        reserva.setStatus(statusReserva);
        reservaRepository.save(reserva);

        atualizarStatusQuarto(quarto, statusReserva);
        redirectAttributes.addFlashAttribute("sucesso", "Reserva salva com sucesso.");
        return "redirect:/reservas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("reserva", reservaRepository.findById(id).orElseThrow());
        carregarCombos(model);
        return "reservas-form";
    }

    @GetMapping("/checkin/{id}")
    public String checkin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Reserva reserva = reservaRepository.findById(id).orElseThrow();

        if (reserva.getStatus() != StatusReserva.PENDENTE && reserva.getStatus() != StatusReserva.CONFIRMADA) {
            redirectAttributes.addFlashAttribute("erro", "Check-in permitido apenas para reservas pendentes ou confirmadas.");
            return "redirect:/reservas";
        }

        if (reserva.getQuarto().getStatus() == StatusQuarto.MANUTENCAO) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível realizar check-in em quarto que está em manutenção.");
            return "redirect:/reservas";
        }

        reserva.setStatus(StatusReserva.CHECKIN);
        reserva.setDataCheckin(LocalDateTime.now());
        reservaRepository.save(reserva);

        Quarto quarto = reserva.getQuarto();
        quarto.setStatus(StatusQuarto.OCUPADO);
        quartoRepository.save(quarto);
        redirectAttributes.addFlashAttribute("sucesso", "Check-in realizado com sucesso.");
        return "redirect:/reservas";
    }

    @GetMapping("/checkout/{id}")
    public String checkout(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Reserva reserva = reservaRepository.findById(id).orElseThrow();

        if (reserva.getStatus() != StatusReserva.CHECKIN) {
            redirectAttributes.addFlashAttribute("erro", "Check-out permitido apenas para reservas que já estão em check-in.");
            return "redirect:/reservas";
        }

        reserva.setStatus(StatusReserva.CHECKOUT);
        reserva.setDataCheckout(LocalDateTime.now());
        reservaRepository.save(reserva);

        Quarto quarto = reserva.getQuarto();
        quarto.setStatus(StatusQuarto.DISPONIVEL);
        quartoRepository.save(quarto);
        redirectAttributes.addFlashAttribute("sucesso", "Check-out realizado com sucesso.");
        return "redirect:/reservas";
    }

    @GetMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Reserva reserva = reservaRepository.findById(id).orElseThrow();

        if (reserva.getStatus() == StatusReserva.CHECKOUT || reserva.getStatus() == StatusReserva.CANCELADA) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível cancelar reserva que já está finalizada ou cancelada.");
            return "redirect:/reservas";
        }

        reserva.setStatus(StatusReserva.CANCELADA);
        reservaRepository.save(reserva);

        Quarto quarto = reserva.getQuarto();
        quarto.setStatus(StatusQuarto.DISPONIVEL);
        quartoRepository.save(quarto);
        redirectAttributes.addFlashAttribute("sucesso", "Reserva cancelada com sucesso.");
        return "redirect:/reservas";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("erro", "Para manter o histórico do sistema, utilize Cancelar em vez de excluir a reserva.");
        return "redirect:/reservas";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("hospedes", hospedeRepository.findAll());
        model.addAttribute("quartos", quartoRepository.findAll());
        model.addAttribute("formasPagamento", formaPagamentoRepository.findAll());
        model.addAttribute("statusReserva", StatusReserva.values());
    }

    private String voltarFormularioReserva(Long id, RedirectAttributes redirectAttributes, String mensagem) {
        redirectAttributes.addFlashAttribute("erro", mensagem);
        return id == null ? "redirect:/reservas/nova" : "redirect:/reservas/editar/" + id;
    }

    private void atualizarStatusQuarto(Quarto quarto, StatusReserva statusReserva) {
        if (statusReserva == StatusReserva.CHECKIN) {
            quarto.setStatus(StatusQuarto.OCUPADO);
        } else if (statusReserva == StatusReserva.CHECKOUT || statusReserva == StatusReserva.CANCELADA) {
            quarto.setStatus(StatusQuarto.DISPONIVEL);
        } else {
            quarto.setStatus(StatusQuarto.RESERVADO);
        }
        quartoRepository.save(quarto);
    }
}
