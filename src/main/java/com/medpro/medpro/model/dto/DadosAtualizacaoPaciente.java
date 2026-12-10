package com.medpro.medpro.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// E-mail e CPF ficam de fora porque não podem ser alterados
public record DadosAtualizacaoPaciente(
        @NotNull Long id,
        @Size(max = 100) String nome,
        @Size(max = 20) String telefone,
        @Valid DadosEndereco endereco) {
}
