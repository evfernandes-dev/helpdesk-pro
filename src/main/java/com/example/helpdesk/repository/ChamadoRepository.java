package com.example.helpdesk.repository;

import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso aos chamados. A ordenação vem no Pageable montado pelo service.
 */
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    Page<Chamado> findByStatus(StatusChamado status, Pageable pageable);
}
