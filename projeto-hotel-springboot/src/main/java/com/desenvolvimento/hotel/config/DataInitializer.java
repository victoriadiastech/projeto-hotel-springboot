package com.desenvolvimento.hotel.config;

import com.desenvolvimento.hotel.model.*;
import com.desenvolvimento.hotel.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final QuartoRepository quartoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           QuartoRepository quartoRepository,
                           FormaPagamentoRepository formaPagamentoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.quartoRepository = quartoRepository;
        this.formaPagamentoRepository = formaPagamentoRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByEmail("admin@hotel.com").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail("admin@hotel.com");
            admin.setSenhaHash(SenhaUtil.sha256("123456"));
            admin.setPerfil("ADMIN");
            usuarioRepository.save(admin);
        }

        if (categoriaRepository.count() == 0) {
            Categoria simples = criarCategoria("Simples", "150.00");
            Categoria casal = criarCategoria("Casal", "220.00");
            Categoria luxo = criarCategoria("Luxo", "350.00");

            criarQuarto("101", "Quarto simples com cama de solteiro", simples);
            criarQuarto("102", "Quarto simples com ar-condicionado", simples);
            criarQuarto("201", "Quarto de casal", casal);
            criarQuarto("202", "Quarto de casal com varanda", casal);
            criarQuarto("301", "Suíte luxo", luxo);
        }

        criarFormaPagamento("Dinheiro");
        criarFormaPagamento("PIX");
        criarFormaPagamento("Cartão de Crédito");
        criarFormaPagamento("Cartão de Débito");
        criarFormaPagamento("Mercado Pago");
    }

    private Categoria criarCategoria(String descricao, String valor) {
        Categoria categoria = new Categoria();
        categoria.setDescricao(descricao);
        categoria.setValorDiaria(new BigDecimal(valor));
        return categoriaRepository.save(categoria);
    }

    private void criarQuarto(String numero, String descricao, Categoria categoria) {
        Quarto quarto = new Quarto();
        quarto.setNumero(numero);
        quarto.setDescricao(descricao);
        quarto.setCategoria(categoria);
        quarto.setStatus(StatusQuarto.DISPONIVEL);
        quartoRepository.save(quarto);
    }

    private void criarFormaPagamento(String nome) {
        if (formaPagamentoRepository.findByNome(nome).isEmpty()) {
            FormaPagamento forma = new FormaPagamento();
            forma.setNome(nome);
            formaPagamentoRepository.save(forma);
        }
    }
}
