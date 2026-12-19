package com.example.helpdesk.service;

import com.example.helpdesk.exception.ChamadoNotFoundException;
import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import com.example.helpdesk.repository.ChamadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Regras de negócio dos chamados. Ao fechar, registra a data de fechamento; ao sair de FECHADO, limpa essa data.
 */
@Service
@Transactional
public class ChamadoService {

    static final int TAMANHO_MAXIMO_PAGINA = 100;

    // mais novos primeiro; o id desempata chamados criados no mesmo instante
    private static final Sort ORDEM = Sort.by(Sort.Order.desc("dataCriacao"), Sort.Order.desc("id"));

    private final ChamadoRepository chamadoRepository;

    public ChamadoService(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    /**
     * Lista paginada, opcionalmente filtrada por status. Página negativa vira 0
     * e o tamanho fica entre 1 e 100, para um cliente não pedir a tabela inteira.
     */
    @Transactional(readOnly = true)
    public Page<Chamado> listar(StatusChamado status, int pagina, int tamanho) {
        Pageable pageable = PageRequest.of(
                Math.max(0, pagina), Math.min(Math.max(1, tamanho), TAMANHO_MAXIMO_PAGINA), ORDEM);
        return status == null
                ? chamadoRepository.findAll(pageable)
                : chamadoRepository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Chamado> buscarPorId(Long id) {
        return chamadoRepository.findById(id);
    }

    public Chamado criar(Chamado chamado) {
        chamado.setId(null);
        chamado.setDataCriacao(LocalDateTime.now());
        if (chamado.getStatus() == null) {
            chamado.setStatus(StatusChamado.ABERTO);
        }
        return chamadoRepository.save(chamado);
    }

    public Chamado atualizar(Long id, Chamado chamadoAtualizado) {
        Chamado chamado = buscarOuLancar(id);

        if (chamadoAtualizado.getTitulo() != null && !chamadoAtualizado.getTitulo().isBlank()) {
            chamado.setTitulo(chamadoAtualizado.getTitulo());
        }
        if (chamadoAtualizado.getDescricao() != null && !chamadoAtualizado.getDescricao().isBlank()) {
            chamado.setDescricao(chamadoAtualizado.getDescricao());
        }
        if (chamadoAtualizado.getStatus() != null) {
            aplicarStatus(chamado, chamadoAtualizado.getStatus());
        }

        return chamadoRepository.save(chamado);
    }

    public Chamado atualizarStatus(Long id, StatusChamado novoStatus) {
        Chamado chamado = buscarOuLancar(id);

        aplicarStatus(chamado, novoStatus);
        return chamadoRepository.save(chamado);
    }

    private Chamado buscarOuLancar(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new ChamadoNotFoundException(id));
    }

    private void aplicarStatus(Chamado chamado, StatusChamado novoStatus) {
        chamado.setStatus(novoStatus);
        if (StatusChamado.FECHADO.equals(novoStatus)) {
            if (chamado.getDataFechamento() == null) {
                chamado.setDataFechamento(LocalDateTime.now());
            }
        } else {
            chamado.setDataFechamento(null);
        }
    }

    public void deletar(Long id) {
        if (!chamadoRepository.existsById(id)) {
            throw new ChamadoNotFoundException(id);
        }
        chamadoRepository.deleteById(id);
    }
}
