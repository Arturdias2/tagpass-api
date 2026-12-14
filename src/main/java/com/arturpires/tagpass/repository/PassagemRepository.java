package com.arturpires.tagpass.repository;

import com.arturpires.tagpass.model.Passagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassagemRepository extends JpaRepository<Passagem, Long> {
    List<Passagem> findByPlacaIgnoreCaseOrderByDataHoraDesc(String placa);
}