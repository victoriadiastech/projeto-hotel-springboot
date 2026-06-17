package com.desenvolvimento.hotel.model;

public enum StatusQuarto {
    DISPONIVEL("Disponível"),
    RESERVADO("Reservado"),
    OCUPADO("Ocupado"),
    MANUTENCAO("Manutenção");

    private final String descricao;

    StatusQuarto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
