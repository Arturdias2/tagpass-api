package com.arturpires.tagpass.service;

import com.arturpires.tagpass.dto.PassagemRequestDTO;
import com.arturpires.tagpass.model.Passagem;
import com.arturpires.tagpass.model.TipoServico;
import com.arturpires.tagpass.model.TipoVeiculo;
import com.arturpires.tagpass.repository.PassagemRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TarifaService {

    private static final BigDecimal TARIFA_BASE_PEDAGIO = new BigDecimal("12.00");
    private static final BigDecimal TARIFA_PRIMEIRA_HORA_ESTACIONAMENTO = new BigDecimal("15.00");
    private static final BigDecimal TARIFA_HORA_ADICIONAL_ESTACIONAMENTO = new BigDecimal("6.00");
    private static final BigDecimal DESCONTO_TAG_AUTOMATICA = new BigDecimal("0.95"); // 5% de desconto

    private final PassagemRepository repository;

    public TarifaService(PassagemRepository repository) {
        this.repository = repository;
    }

    public Passagem registrarPassagem(PassagemRequestDTO dto) {
        BigDecimal valorFinal = calcularTarifa(
                dto.tipoServico(),
                dto.tipoVeiculo(),
                dto.minutosPermanencia()
        );

        Passagem passagem = new Passagem();
        passagem.setPlaca(dto.placa().toUpperCase().trim());
        passagem.setTagCodigo(dto.tagCodigo().trim());
        passagem.setTipoServico(dto.tipoServico());
        passagem.setTipoVeiculo(dto.tipoVeiculo());
        passagem.setLocal(dto.local().trim());
        passagem.setMinutosPermanencia(
                dto.tipoServico() == TipoServico.ESTACIONAMENTO ? dto.minutosPermanencia() : 0
        );
        passagem.setValorCobrado(valorFinal);
        passagem.setDataHora(LocalDateTime.now());

        return repository.save(passagem);
    }

    public BigDecimal calcularTarifa(TipoServico servico, TipoVeiculo veiculo, Integer minutosPermanencia) {
        BigDecimal multiplicador = obterMultiplicadorVeiculo(veiculo);
        BigDecimal valorBruto;

        if (servico == TipoServico.PEDAGIO) {
            valorBruto = TARIFA_BASE_PEDAGIO.multiply(multiplicador);
        } else {
            valorBruto = calcularEstacionamento(minutosPermanencia).multiply(multiplicador);
        }

        return valorBruto
                .multiply(DESCONTO_TAG_AUTOMATICA)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularEstacionamento(Integer minutos) {
        if (minutos == null || minutos <= 15) {
            return BigDecimal.ZERO; // Tolerância de 15 minutos
        }
        if (minutos <= 60) {
            return TARIFA_PRIMEIRA_HORA_ESTACIONAMENTO;
        }
        int minutosExcedentes = minutos - 60;
        int horasAdicionais = (int) Math.ceil(minutosExcedentes / 60.0);

        return TARIFA_PRIMEIRA_HORA_ESTACIONAMENTO.add(
                TARIFA_HORA_ADICIONAL_ESTACIONAMENTO.multiply(BigDecimal.valueOf(horasAdicionais))
        );
    }

    private BigDecimal obterMultiplicadorVeiculo(TipoVeiculo veiculo) {
        return switch (veiculo) {
            case MOTO -> new BigDecimal("0.50");
            case PASSEIO -> new BigDecimal("1.00");
            case CAMINHAO -> new BigDecimal("2.50");
        };
    }

    public List<Passagem> listarTodas() {
        return repository.findAll();
    }

    public List<Passagem> buscarPorPlaca(String placa) {
        return repository.findByPlacaIgnoreCaseOrderByDataHoraDesc(placa);
    }
}