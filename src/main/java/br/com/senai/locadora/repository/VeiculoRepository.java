package br.com.senai.locadora.repository;

import br.com.senai.locadora.entity.Categoria;
import br.com.senai.locadora.entity.StatusLocacao;
import br.com.senai.locadora.entity.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/*
 * ============================================================================
 *  VeiculoRepository   (na base: ItemRepository)
 * ============================================================================
 *  JpaRepository<Veiculo, Long> já dá: save, findById, findAll, existsById...
 *  Os métodos abaixo são QUERY METHODS: o Spring monta o SQL pelo NOME.
 *
 *  NOVIDADE: buscarDisponiveis com SUBCONSULTA "NOT EXISTS".
 *    Leia assim: "veículos ativos para os quais NÃO EXISTE nenhuma locação
 *    ATIVA cujo período cruza com o período pedido".
 * ============================================================================
 */
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    List<Veiculo> findAllByOrderByIdAsc();

    List<Veiculo> findByCategoriaOrderByIdAsc(Categoria categoria);

    boolean existsByPlaca(String placa);

    /** Para o PUT: "existe OUTRO veículo (id diferente) com esta placa?" */
    boolean existsByPlacaAndIdNot(String placa, Long id);

    /*
     * Fórmula de conflito para DIAS INTEIROS (inclusiva, com <= e >=):
     *     l.dataInicio <= :fim  AND  l.dataFim >= :inicio
     * Com <= e >= o dia da devolução também conta como ocupado.
     * (Compare com o de salas, que usa < e > porque lá é hora.)
     */
    @Query("""
            SELECT v FROM Veiculo v
            WHERE v.ativo = true
              AND NOT EXISTS (
                    SELECT l FROM Locacao l
                    WHERE l.veiculo = v
                      AND l.status = :status
                      AND l.dataInicio <= :fim
                      AND l.dataFim >= :inicio
              )
            ORDER BY v.id
            """)
    List<Veiculo> buscarDisponiveis(@Param("inicio") LocalDate inicio,
                                    @Param("fim") LocalDate fim,
                                    @Param("status") StatusLocacao status);
}
