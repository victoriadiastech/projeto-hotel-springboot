package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.StatusQuarto;
import com.desenvolvimento.hotel.model.StatusReserva;
import com.desenvolvimento.hotel.repository.HospedeRepository;
import com.desenvolvimento.hotel.repository.QuartoRepository;
import com.desenvolvimento.hotel.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;
    private final ReservaRepository reservaRepository;

    public DashboardController(HospedeRepository hospedeRepository,
                               QuartoRepository quartoRepository,
                               ReservaRepository reservaRepository) {
        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("totalHospedes", hospedeRepository.countByAtivoTrue());
        model.addAttribute("totalQuartos", quartoRepository.count());
        model.addAttribute("quartosDisponiveis", quartoRepository.countByStatus(StatusQuarto.DISPONIVEL));
        model.addAttribute("reservasPendentes", reservaRepository.countByStatus(StatusReserva.PENDENTE));
        model.addAttribute("reservasAtivas", reservaRepository.countByStatus(StatusReserva.CHECKIN));
        return "dashboard";
    }
}
