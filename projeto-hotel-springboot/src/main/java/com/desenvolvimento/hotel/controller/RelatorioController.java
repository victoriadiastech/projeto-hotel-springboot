package com.desenvolvimento.hotel.controller;

import com.desenvolvimento.hotel.model.Reserva;
import com.desenvolvimento.hotel.model.StatusReserva;
import com.desenvolvimento.hotel.repository.ReservaRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Controller
public class RelatorioController {
    private final ReservaRepository reservaRepository;

    private static final DateTimeFormatter DATA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_INPUT_FORMATTER = DateTimeFormatter.ISO_DATE;
    private static final DateTimeFormatter HORA_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public RelatorioController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/relatorios/reservas")
    public String relatorioReservas(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                                    @RequestParam(required = false) StatusReserva status,
                                    HttpSession session,
                                    Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        LocalDateTime agora = LocalDateTime.now();
        List<Reserva> reservas = buscarReservas(dataInicio, dataFim, status);

        model.addAttribute("dataInicio", dataInicio == null ? "" : dataInicio.format(DATA_INPUT_FORMATTER));
        model.addAttribute("dataFim", dataFim == null ? "" : dataFim.format(DATA_INPUT_FORMATTER));
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("statusReserva", StatusReserva.values());
        model.addAttribute("dataEmissao", agora.format(DATA_FORMATTER));
        model.addAttribute("horaEmissao", agora.format(HORA_FORMATTER));
        model.addAttribute("filtroStatus", status == null ? "Todos" : status.getDescricao());
        model.addAttribute("periodoRelatorio", montarPeriodo(dataInicio, dataFim));
        model.addAttribute("reservas", reservas);
        model.addAttribute("totalReservas", reservas.size());
        model.addAttribute("totalFinalizadas", contarPorStatus(reservas, StatusReserva.CHECKOUT));
        model.addAttribute("totalCanceladas", contarPorStatus(reservas, StatusReserva.CANCELADA));
        model.addAttribute("receitaEstimativa", MOEDA.format(calcularReceitaEstimativa(reservas)));
        return "relatorio-reservas";
    }

    @GetMapping("/relatorios/reservas/pdf")
    public void gerarPdf(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                         @RequestParam(required = false) StatusReserva status,
                         HttpServletResponse response) throws IOException, DocumentException {
        List<Reserva> reservas = buscarReservas(dataInicio, dataFim, status);
        LocalDateTime agora = LocalDateTime.now();
        String filtroStatus = status == null ? "Todos" : status.getDescricao();
        String periodo = montarPeriodo(dataInicio, dataFim);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=relatorio-reservas.pdf");

        Document document = new Document(PageSize.A4.rotate(), 28, 28, 26, 26);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Color azulMarinho = new Color(44, 62, 80);
        Color cinzaClaro = new Color(245, 245, 245);
        Color borda = new Color(190, 190, 190);

        Font titulo = new Font(Font.HELVETICA, 18, Font.BOLD, Color.WHITE);
        Font subtituloBranco = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.WHITE);
        Font meta = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.BLACK);
        Font metaBold = new Font(Font.HELVETICA, 8, Font.BOLD, Color.BLACK);
        Font cabecalho = new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE);
        Font celula = new Font(Font.HELVETICA, 7, Font.NORMAL, Color.BLACK);
        Font celulaBold = new Font(Font.HELVETICA, 7, Font.BOLD, Color.BLACK);
        Font statusFont = new Font(Font.HELVETICA, 7, Font.BOLD, Color.BLACK);

        PdfPTable faixaTitulo = new PdfPTable(1);
        faixaTitulo.setWidthPercentage(100);
        PdfPCell tituloCell = new PdfPCell();
        tituloCell.setBackgroundColor(azulMarinho);
        tituloCell.setPaddingTop(14);
        tituloCell.setPaddingBottom(14);
        tituloCell.setBorderColor(azulMarinho);

        Paragraph nomeHotel = new Paragraph("Hotel & Pousada", titulo);
        nomeHotel.setAlignment(Element.ALIGN_CENTER);
        tituloCell.addElement(nomeHotel);

        Paragraph nomeRelatorio = new Paragraph("Relatório de Reservas", subtituloBranco);
        nomeRelatorio.setAlignment(Element.ALIGN_CENTER);
        tituloCell.addElement(nomeRelatorio);

        faixaTitulo.addCell(tituloCell);
        faixaTitulo.setSpacingAfter(12);
        document.add(faixaTitulo);

        PdfPTable dados = new PdfPTable(3);
        dados.setWidthPercentage(100);
        dados.setWidths(new float[]{1.2f, 1.2f, 1.0f});
        dados.addCell(celulaSemBorda("Emitido em: " + agora.format(DATA_FORMATTER) + " " + agora.format(DateTimeFormatter.ofPattern("HH:mm")), meta));
        dados.addCell(celulaSemBorda("Período: " + periodo, meta));
        dados.addCell(celulaSemBorda("Status: " + filtroStatus, meta));
        dados.setSpacingAfter(14);
        document.add(dados);

        PdfPTable indicadores = new PdfPTable(4);
        indicadores.setWidthPercentage(100);
        indicadores.setWidths(new float[]{1f, 1f, 1f, 1.25f});
        indicadores.addCell(indicadorPdf("Total de Reservas: " + reservas.size(), metaBold, cinzaClaro, borda));
        indicadores.addCell(indicadorPdf("Finalizadas: " + contarPorStatus(reservas, StatusReserva.CHECKOUT), metaBold, cinzaClaro, borda));
        indicadores.addCell(indicadorPdf("Canceladas: " + contarPorStatus(reservas, StatusReserva.CANCELADA), metaBold, cinzaClaro, borda));
        indicadores.addCell(indicadorPdf("Receita Estimada: " + MOEDA.format(calcularReceitaEstimativa(reservas)), metaBold, cinzaClaro, borda));
        indicadores.setSpacingAfter(16);
        document.add(indicadores);

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.8f, 2.6f, 0.95f, 0.95f, 1.45f, 1.35f, 0.8f, 1.0f});

        adicionarCabecalho(table, cabecalho, "Hóspede", "Quarto", "Entrada", "Saída", "Status", "Pagamento", "Parcelas", "Total");

        for (Reserva r : reservas) {
            adicionarCelula(table, celula, r.getHospede().getNomeCompleto());
            adicionarCelula(table, celula, r.getQuarto().getNumero() + " - " + r.getQuarto().getDescricao());
            adicionarCelulaCentralizada(table, celula, r.getDataEntrada().format(DATA_FORMATTER));
            adicionarCelulaCentralizada(table, celula, r.getDataSaida().format(DATA_FORMATTER));
            adicionarCelulaStatus(table, statusFont, r.getStatus());
            adicionarCelulaCentralizada(table, celula, r.getFormaPagamento().getNome());
            adicionarCelulaCentralizada(table, celula, String.valueOf(r.getParcelas() == null ? 1 : r.getParcelas()) + "x");
            adicionarCelulaCentralizada(table, celulaBold, MOEDA.format(r.getValorTotal()));
        }

        if (reservas.isEmpty()) {
            PdfPCell vazio = new PdfPCell(new Phrase("Nenhuma reserva encontrada.", celula));
            vazio.setColspan(8);
            vazio.setPadding(9);
            vazio.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(vazio);
        }

        document.add(table);
        document.close();
    }


    private long contarPorStatus(List<Reserva> reservas, StatusReserva status) {
        return reservas.stream().filter(r -> r.getStatus() == status).count();
    }

    private BigDecimal calcularReceitaEstimativa(List<Reserva> reservas) {
        return reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA
                        || r.getStatus() == StatusReserva.CHECKIN
                        || r.getStatus() == StatusReserva.CHECKOUT)
                .map(Reserva::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Reserva> buscarReservas(LocalDate dataInicio, LocalDate dataFim, StatusReserva status) {
        return reservaRepository.findAll().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> dataInicio == null || !r.getDataEntrada().isBefore(dataInicio))
                .filter(r -> dataFim == null || !r.getDataSaida().isAfter(dataFim))
                .toList();
    }

    private String montarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String inicio = dataInicio == null ? "Todos" : dataInicio.format(DATA_FORMATTER);
        String fim = dataFim == null ? "Todos" : dataFim.format(DATA_FORMATTER);
        return inicio + " até " + fim;
    }

    private PdfPCell celulaSemBorda(String valor, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(valor, font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    private PdfPCell indicadorPdf(String valor, Font font, Color background, Color border) {
        PdfPCell cell = new PdfPCell(new Phrase(valor, font));
        cell.setBackgroundColor(background);
        cell.setBorderColor(border);
        cell.setPadding(11);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private void adicionarCabecalho(PdfPTable table, Font font, String... valores) {
        for (String valor : valores) {
            PdfPCell cell = new PdfPCell(new Phrase(valor, font));
            cell.setBackgroundColor(new Color(44, 62, 80));
            cell.setPadding(7);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }

    private void adicionarCelula(PdfPTable table, Font font, String valor) {
        PdfPCell cell = new PdfPCell(new Phrase(valor == null ? "" : valor, font));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void adicionarCelulaCentralizada(PdfPTable table, Font font, String valor) {
        PdfPCell cell = new PdfPCell(new Phrase(valor == null ? "" : valor, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void adicionarCelulaStatus(PdfPTable table, Font font, StatusReserva status) {
        PdfPCell cell = new PdfPCell(new Phrase(status == null ? "" : status.getDescricao(), font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(corStatusPdf(status));
        table.addCell(cell);
    }

    private Color corStatusPdf(StatusReserva status) {
        if (status == null) {
            return Color.WHITE;
        }
        return switch (status) {
            case PENDENTE -> new Color(255, 230, 130);
            case CONFIRMADA -> new Color(144, 220, 245);
            case CHECKIN -> new Color(145, 205, 255);
            case CHECKOUT -> new Color(145, 220, 170);
            case CANCELADA -> new Color(255, 150, 160);
        };
    }
}
