package br.com.senai.locadora.exception;

/*
 * ============================================================================
 *  [FIXO] RegraNegocioException -> HTTP 422 Unprocessable Entity
 * ============================================================================
 *  Copie igual. Não precisa trocar NADA.
 *
 *  QUANDO LANÇAR (no service):
 *    O JSON veio certo, mas o CONTEÚDO viola uma regra do negócio. Exemplos:
 *      - item/sala/livro/médico INATIVO
 *      - quantidade acima da capacidade / estoque insuficiente
 *      - período inválido (início depois do fim), data no passado
 *      - limite atingido (leitor já tem 3 empréstimos, técnico lotado...)
 *
 *  422 x 400:
 *    400 = requisição mal formada (campo faltando, tipo errado, JSON quebrado)
 *    422 = requisição bem formada, mas que a regra de negócio não permite
 *  Muitos professores aceitam 400 nesses casos também. O importante é ser
 *  COERENTE e saber justificar.
 * ============================================================================
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
