package com.arturpires.tagpass.service;

import com.arturpires.tagpass.dto.PassagemRequestDTO;
import com.arturpires.tagpass.model.Passagem;
import com.arturpires.tagpass.model.TipoServico;
import com.arturpires.tagpass.model.TipoVeiculo;
import com.arturpires.tagpass.repository.PassagemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarifaServiceTest {

    @Mock
    private PassagemRepository repository;

    @InjectMocks
    private TarifaService service;

    @Test
    @DisplayName("Deve calcular tarifa de pedágio para carro de passeio com desconto de 5% da Tag")
    void deveCalcularTarifaPedagioPasseio() {
        BigDecimal valor = service.calcularTarifa(TipoServico.PEDAGIO, TipoVeiculo.PASSEIO, 0);
        // Base 12.00 * 1.00 * 0.95 = 11.40
        assertEquals(new BigDecimal("11.40"), valor);
    }

    @Test
    @DisplayName("Deve aplicar multiplicador de 2.5x para caminhão no pedágio")
    void deveCalcularTarifaPedagioCaminhao() {
        BigDecimal valor = service.calcularTarifa(TipoServico.PEDAGIO, TipoVeiculo.CAMINHAO, 0);
        // Base 12.00 * 2.50 * 0.95 = 28.50
        assertEquals(new BigDecimal("28.50"), valor);
    }

    @Test
    @DisplayName("Deve conceder isenção para estacionamento dentro da tolerância de 15 minutos")
    void deveIsentarEstacionamentoAte15Minutos() {
        BigDecimal valor = service.calcularTarifa(TipoServico.ESTACIONAMENTO, TipoVeiculo.PASSEIO, 15);
        assertEquals(new BigDecimal("0.00"), valor);
    }

    @Test
    @DisplayName("Deve cobrar primeira hora mais fração arredondada no estacionamento")
    void deveCalcularEstacionamentoComHorasAdicionais() {
        // 95 minutos = 1ª hora (15.00) + 1 hora adicional (6.00) = 21.00 * 0.95 = 19.95
        BigDecimal valor = service.calcularTarifa(TipoServico.ESTACIONAMENTO, TipoVeiculo.PASSEIO, 95);
        assertEquals(new BigDecimal("19.95"), valor);
    }

    @Test
    @DisplayName("Deve registrar passagem normalizando placa e persistindo no repositório")
    void deveRegistrarPassagemComSucesso() {
        PassagemRequestDTO dto = new PassagemRequestDTO(
                "abc1d23",
                "TAG-998877",
                TipoServico.PEDAGIO,
                TipoVeiculo.MOTO,
                "Praça BR-040 Km 520",
                0
        );

        when(repository.save(any(Passagem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Passagem resultado = service.registrarPassagem(dto);

        assertNotNull(resultado);
        assertEquals("ABC1D23", resultado.getPlaca());
        assertEquals(new BigDecimal("5.70"), resultado.getValorCobrado());
        verify(repository, times(1)).save(any(Passagem.class));
    }
}