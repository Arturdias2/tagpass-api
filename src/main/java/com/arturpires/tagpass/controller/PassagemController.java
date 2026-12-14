package com.arturpires.tagpass.controller;

import com.arturpires.tagpass.dto.PassagemRequestDTO;
import com.arturpires.tagpass.model.Passagem;
import com.arturpires.tagpass.service.TarifaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/passagens")
public class PassagemController {

    private final TarifaService tarifaService;

    public PassagemController(TarifaService tarifaService) {
        this.tarifaService = tarifaService;
    }

    @PostMapping
    public ResponseEntity<Passagem> registrar(@RequestBody @Valid PassagemRequestDTO request) {
        Passagem salva = tarifaService.registrarPassagem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @GetMapping
    public ResponseEntity<List<Passagem>> listarTodas() {
        return ResponseEntity.ok(tarifaService.listarTodas());
    }

    @GetMapping("/veiculo/{placa}")
    public ResponseEntity<List<Passagem>> buscarPorPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(tarifaService.buscarPorPlaca(placa));
    }
}