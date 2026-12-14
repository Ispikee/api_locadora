package br.com.senai.locadora.repository;

import br.com.senai.locadora.entity.Locacao;
import br.com.senai.locadora.entity.StatusLocacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/*
 * ============================================================================
 *  LocacaoRepository   (na base: SolicitacaoRepository)
 * ============================================================================
 */
public interface LocacaoRepository extends JpaRepository<Locacao, Long> {

    /*
     * FILTROS OPCIONAIS numa consulta só.
     *   (:veiculoId IS NULL OR ...)  -> Long: pode mandar null, funciona.
     *   (:status IS NULL OR ...)     -> enum: pode mandar null, funciona.
     *   (:cpf = '' OR ...)           -> TEXTO: NÃO mande null! O PostgreSQL
     *        não descobre o tipo de um texto null e dá erro 500. O service
     *        manda "" (vazio) quando o filtro não veio.
     */
    @Query("""
            SELECT l FROM Locacao l
            WHERE (:veiculoId IS NULL OR l.veiculo.id = :veiculoId)
              AND (:status IS NULL OR l.status = :status)
              AND (:cpf = '' OR l.cpfCliente = :cpf)
            ORDER BY l.id
            """)
    List<Locacao> filtrar(@Param("veiculoId") Long veiculoId,
                          @Param("status") StatusLocacao status,
                          @Param("cpf") String cpf);

    /*
     * CONFLITO DE DATAS (consulta no BANCO, como o enunciado exige).
     *   - mesmo veículo
     *   - só locações ATIVA (canceladas/finalizadas não ocupam o carro)
     *   - períodos se cruzam (fórmula INCLUSIVA para dias inteiros)
     *   - l.id <> :idIgnorado -> no PUT a própria locação não conta.
     *     No POST o service passa -1 (nenhum id é -1, então ninguém é ignorado).
     */
    @Query("""
            SELECT COUNT(l) > 0 FROM Locacao l
            WHERE l.veiculo.id = :veiculoId
              AND l.status = :status
              AND l.dataInicio <= :fim
              AND l.dataFim >= :inicio
              AND l.id <> :idIgnorado
            """)
    boolean existeConflito(@Param("veiculoId") Long veiculoId,
                           @Param("inicio") LocalDate inicio,
                           @Param("fim") LocalDate fim,
                           @Param("status") StatusLocacao status,
                           @Param("idIgnorado") Long idIgnorado);
}
