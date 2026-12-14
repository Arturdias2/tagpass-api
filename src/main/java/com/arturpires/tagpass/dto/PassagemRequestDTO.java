package com.arturpires.tagpass.dto;

import com.arturpires.tagpass.model.TipoServico;
import com.arturpires.tagpass.model.TipoVeiculo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PassagemRequestDTO(
        @NotBlank(message = "A placa do veículo é obrigatória")
        String placa,

        @NotBlank(message = "O código da Tag é obrigatório")
        String tagCodigo,

        @NotNull(message = "O tipo de serviço é obrigatório")
        TipoServico tipoServico,

        @NotNull(message = "O tipo de veículo é obrigatório")
        TipoVeiculo tipoVeiculo,

        @NotBlank(message = "O local da passagem é obrigatório")
        String local,

        @PositiveOrZero(message = "Os minutos de permanência não podem ser negativos")
        Integer minutosPermanencia
) {}