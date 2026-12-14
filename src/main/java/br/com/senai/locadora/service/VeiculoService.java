package br.com.senai.locadora.service;

import br.com.senai.locadora.dto.VeiculoRequestDTO;
import br.com.senai.locadora.dto.VeiculoResponseDTO;
import br.com.senai.locadora.entity.Categoria;
import br.com.senai.locadora.entity.StatusLocacao;
import br.com.senai.locadora.entity.Veiculo;
import br.com.senai.locadora.exception.ConflitoException;
import br.com.senai.locadora.exception.RecursoNaoEncontradoException;
import br.com.senai.locadora.exception.RegraNegocioException;
import br.com.senai.locadora.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

/*
 * ============================================================================
 *  VeiculoService   (na base: ItemService)
 * ============================================================================
 *  REGRAS:
 *   [REGRA 1] placa única                       -> 409 (ConflitoException)
 *   [REGRA 2] ano <= ano atual + 1              -> 422 (RegraNegocioException)
 *   [REGRA 3] disponíveis: período válido       -> 422
 *             (dataFim >= dataInicio)
 * ============================================================================
 */
@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;

    public VeiculoService(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional
    public VeiculoResponseDTO cadastrar(VeiculoRequestDTO dto) {
        // [REGRA 1]
        if (veiculoRepository.existsByPlaca(dto.placa())) {
            throw new ConflitoException("Já existe um veículo cadastrado com a placa " + dto.placa());
        }
        validarAno(dto.ano());

        Veiculo veiculo = new Veiculo();
        copiarDados(dto, veiculo);
        return VeiculoResponseDTO.fromEntity(veiculoRepository.save(veiculo));
    }

    /** categoria == null -> todos; senão filtra. */
    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listar(Categoria categoria) {
        List<Veiculo> veiculos = (categoria == null)
                ? veiculoRepository.findAllByOrderByIdAsc()
                : veiculoRepository.findByCategoriaOrderByIdAsc(categoria);
        return veiculos.stream().map(VeiculoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listarDisponiveis(LocalDate dataInicio, LocalDate dataFim) {
        // [REGRA 3]
        if (dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de término não pode ser anterior à data de início.");
        }
        return veiculoRepository.buscarDisponiveis(dataInicio, dataFim, StatusLocacao.ATIVA)
                .stream().map(VeiculoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponseDTO buscarPorId(Long id) {
        return VeiculoResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    /*
     * Alterar o valorDiaria aqui NÃO muda locações antigas: cada locação
     * guardou a própria cópia do valor (ver LocacaoService).
     */
    @Transactional
    public VeiculoResponseDTO atualizar(Long id, VeiculoRequestDTO dto) {
        Veiculo veiculo = buscarEntidadePorId(id);   // 404 se não existir

        // [REGRA 1] no PUT: ignora o próprio veículo
        if (veiculoRepository.existsByPlacaAndIdNot(dto.placa(), id)) {
            throw new ConflitoException("Já existe outro veículo cadastrado com a placa " + dto.placa());
        }
        validarAno(dto.ano());

        copiarDados(dto, veiculo);
        return VeiculoResponseDTO.fromEntity(veiculoRepository.save(veiculo));
    }

    /** Usado também pelo LocacaoService (por isso é public). */
    @Transactional(readOnly = true)
    public Veiculo buscarEntidadePorId(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com o id " + id));
    }

    // [REGRA 2] depende do ano ATUAL -> não dá para fazer com anotação no DTO
    private void validarAno(Integer ano) {
        int anoMaximo = Year.now().getValue() + 1;
        if (ano > anoMaximo) {
            throw new RegraNegocioException("O ano do veículo não pode ser maior que " + anoMaximo + ".");
        }
    }

    private void copiarDados(VeiculoRequestDTO dto, Veiculo veiculo) {
        veiculo.setPlaca(dto.placa());
        veiculo.setMarca(dto.marca());
        veiculo.setModelo(dto.modelo());
        veiculo.setAno(dto.ano());
        veiculo.setCategoria(dto.categoria());
        veiculo.setValorDiaria(dto.valorDiaria());
        veiculo.setAtivo(dto.ativo() != null ? dto.ativo() : Boolean.TRUE);
    }
}
