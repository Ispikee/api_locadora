package br.com.senai.locadora.service;

import br.com.senai.locadora.dto.LocacaoRequestDTO;
import br.com.senai.locadora.dto.LocacaoResponseDTO;
import br.com.senai.locadora.entity.Locacao;
import br.com.senai.locadora.entity.StatusLocacao;
import br.com.senai.locadora.entity.Veiculo;
import br.com.senai.locadora.exception.ConflitoException;
import br.com.senai.locadora.exception.RecursoNaoEncontradoException;
import br.com.senai.locadora.exception.RegraNegocioException;
import br.com.senai.locadora.repository.LocacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/*
 * ============================================================================
 *  LocacaoService   (na base: SolicitacaoService)   *** O CORAÇÃO DA NOTA ***
 * ============================================================================
 *  REGRAS (registrar e atualizar):
 *   [REGRA 1] veículo existe (404) e está ativo (422)
 *   [REGRA 2] dataInicio >= hoje                         -> 422
 *   [REGRA 3] dataFim >= dataInicio                      -> 422
 *   [REGRA 4] no máximo 30 diárias                       -> 422
 *   [REGRA 5] sem conflito com locação ATIVA do veículo  -> 409
 *             (no PUT, ignorando a própria locação)
 *   [REGRA 6] cálculo: diárias, valorDiaria (cópia do veículo), total,
 *             10% de desconto com 7 diárias ou mais
 *   [REGRA 7] status inicial ATIVA; no PUT o status é preservado
 *   [REGRA 8] PUT só em locação ATIVA                    -> 409
 *  FINALIZAR
 *   [REGRA 9] só ATIVA                                   -> 409
 *  CANCELAR
 *   [REGRA 10] só ATIVA                                  -> 409
 *   [REGRA 11] só antes do início (dataInicio > hoje)    -> 422
 *
 *  409 x 422 (como decidir):
 *    409 = conflita com o ESTADO ATUAL de algo (outra locação no mesmo
 *          período, status que não permite a ação).
 *    422 = os dados até têm formato certo, mas quebram uma regra
 *          (período invertido, veículo inativo, acima de 30 diárias).
 * ============================================================================
 */
@Service
public class LocacaoService {

    // Constantes: número "mágico" do enunciado vira constante com nome
    private static final int MAXIMO_DIARIAS = 30;
    private static final int DIARIAS_PARA_DESCONTO = 7;
    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.90");   // paga 90% = 10% off
    /** No POST não há locação para ignorar: -1 nunca é um id real. */
    private static final Long NENHUM_ID = -1L;

    private final LocacaoRepository locacaoRepository;
    private final VeiculoService veiculoService;

    public LocacaoService(LocacaoRepository locacaoRepository, VeiculoService veiculoService) {
        this.locacaoRepository = locacaoRepository;
        this.veiculoService = veiculoService;
    }

    // =========================================================================
    // POST /locacoes
    // =========================================================================
    @Transactional
    public LocacaoResponseDTO registrar(LocacaoRequestDTO dto) {
        Veiculo veiculo = veiculoService.buscarEntidadePorId(dto.veiculoId());   // [REGRA 1] 404
        validarRegras(dto, veiculo, NENHUM_ID);

        Locacao locacao = new Locacao();
        copiarDadosECalcular(dto, veiculo, locacao);
        locacao.setStatus(StatusLocacao.ATIVA);   // [REGRA 7]

        return LocacaoResponseDTO.fromEntity(locacaoRepository.save(locacao));
    }

    // =========================================================================
    // GET /locacoes?veiculoId=&status=&cpfCliente=
    // =========================================================================
    @Transactional(readOnly = true)
    public List<LocacaoResponseDTO> listar(Long veiculoId, StatusLocacao status, String cpfCliente) {
        // TEXTO nunca vai null para a query (ver LocacaoRepository.filtrar)
        String cpf = (cpfCliente == null) ? "" : cpfCliente.trim();
        return locacaoRepository.filtrar(veiculoId, status, cpf)
                .stream().map(LocacaoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public LocacaoResponseDTO buscarPorId(Long id) {
        return LocacaoResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    // =========================================================================
    // PUT /locacoes/{id}
    // =========================================================================
    @Transactional
    public LocacaoResponseDTO atualizar(Long id, LocacaoRequestDTO dto) {
        Locacao locacao = buscarEntidadePorId(id);   // 404

        // [REGRA 8]
        if (locacao.getStatus() != StatusLocacao.ATIVA) {
            throw new ConflitoException("Somente locações ATIVA podem ser alteradas. Status atual: "
                    + locacao.getStatus() + ".");
        }

        Veiculo veiculo = veiculoService.buscarEntidadePorId(dto.veiculoId());   // 404
        validarRegras(dto, veiculo, id);   // id -> a própria locação não conta como conflito

        // O valor da diária é copiado de novo do veículo, pois o veículo pode
        // ter mudado. O id e o status continuam os mesmos.
        copiarDadosECalcular(dto, veiculo, locacao);
        return LocacaoResponseDTO.fromEntity(locacaoRepository.save(locacao));
    }

    // =========================================================================
    // PATCH /locacoes/{id}/finalizacao
    // =========================================================================
    @Transactional
    public LocacaoResponseDTO finalizar(Long id) {
        Locacao locacao = buscarEntidadePorId(id);
        // [REGRA 9]
        if (locacao.getStatus() != StatusLocacao.ATIVA) {
            throw new ConflitoException("Somente locações ATIVA podem ser finalizadas. Status atual: "
                    + locacao.getStatus() + ".");
        }
        locacao.setStatus(StatusLocacao.FINALIZADA);
        return LocacaoResponseDTO.fromEntity(locacaoRepository.save(locacao));
    }

    // =========================================================================
    // PATCH /locacoes/{id}/cancelamento
    // =========================================================================
    @Transactional
    public LocacaoResponseDTO cancelar(Long id) {
        Locacao locacao = buscarEntidadePorId(id);
        // [REGRA 10]
        if (locacao.getStatus() != StatusLocacao.ATIVA) {
            throw new ConflitoException("Somente locações ATIVA podem ser canceladas. Status atual: "
                    + locacao.getStatus() + ".");
        }
        // [REGRA 11] no dia do início (ou depois) o carro já foi retirado
        if (!locacao.getDataInicio().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A locação só pode ser cancelada antes da data de início.");
        }
        locacao.setStatus(StatusLocacao.CANCELADA);
        return LocacaoResponseDTO.fromEntity(locacaoRepository.save(locacao));
    }

    @Transactional(readOnly = true)
    public Locacao buscarEntidadePorId(Long id) {
        return locacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Locação não encontrada com o id " + id));
    }

    // =========================================================================
    // Regras compartilhadas pelo POST e pelo PUT (escreva UMA vez só)
    // =========================================================================
    private void validarRegras(LocacaoRequestDTO dto, Veiculo veiculo, Long idIgnorado) {
        // [REGRA 1] Boolean.TRUE.equals(...) evita NullPointerException
        if (!Boolean.TRUE.equals(veiculo.getAtivo())) {
            throw new RegraNegocioException("O veículo informado está inativo e não aceita novas locações.");
        }
        // [REGRA 2]
        if (dto.dataInicio().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data de início não pode ser anterior à data atual.");
        }
        // [REGRA 3] isBefore -> mesmo dia é permitido (1 diária)
        if (dto.dataFim().isBefore(dto.dataInicio())) {
            throw new RegraNegocioException("A data de término não pode ser anterior à data de início.");
        }
        // [REGRA 4]
        if (calcularDiarias(dto.dataInicio(), dto.dataFim()) > MAXIMO_DIARIAS) {
            throw new RegraNegocioException("Uma locação pode ter no máximo " + MAXIMO_DIARIAS + " diárias.");
        }
        // [REGRA 5] consulta no BANCO
        boolean conflito = locacaoRepository.existeConflito(
                veiculo.getId(), dto.dataInicio(), dto.dataFim(), StatusLocacao.ATIVA, idIgnorado);
        if (conflito) {
            throw new ConflitoException("O veículo já possui uma locação ativa nesse período.");
        }
    }

    /*
     * [REGRA 6] CÁLCULO
     *  - DAYS.between(10/03, 12/03) = 2 -> +1 porque os DOIS dias contam = 3
     *  - BigDecimal: use .multiply() (nunca *) e setScale(2, HALF_UP) para
     *    arredondar em 2 casas, do jeito que aprendemos na escola.
     *  Exemplo: 7 diárias x 100.00 = 700.00 -> x 0.90 = 630.00
     */
    private void copiarDadosECalcular(LocacaoRequestDTO dto, Veiculo veiculo, Locacao locacao) {
        int diarias = calcularDiarias(dto.dataInicio(), dto.dataFim());
        BigDecimal valorDiaria = veiculo.getValorDiaria();

        BigDecimal total = valorDiaria.multiply(BigDecimal.valueOf(diarias));
        if (diarias >= DIARIAS_PARA_DESCONTO) {
            total = total.multiply(FATOR_DESCONTO);
        }

        locacao.setCliente(dto.cliente());
        locacao.setCpfCliente(dto.cpfCliente());
        locacao.setDataInicio(dto.dataInicio());
        locacao.setDataFim(dto.dataFim());
        locacao.setVeiculo(veiculo);
        locacao.setQuantidadeDiarias(diarias);
        locacao.setValorDiaria(valorDiaria);
        locacao.setValorTotal(total.setScale(2, RoundingMode.HALF_UP));
    }

    private int calcularDiarias(LocalDate inicio, LocalDate fim) {
        return (int) ChronoUnit.DAYS.between(inicio, fim) + 1;
    }
}
