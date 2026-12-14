package br.com.senai.locadora.exception;

/*
 * ============================================================================
 *  [FIXO] ConflitoException -> HTTP 409 Conflict
 * ============================================================================
 *  Copie igual. Não precisa trocar NADA.
 *
 *  QUANDO LANÇAR (no service):
 *    A operação conflita com o ESTADO ATUAL dos dados. Exemplos:
 *      - valor que deveria ser ÚNICO já existe (código, ISBN, CRM, placa, e-mail)
 *      - conflito de horário/datas com outro registro
 *      - mudança de status inválida (cancelar o que já está cancelado,
 *        devolver o que já foi devolvido, resolver chamado que não foi atribuído)
 *      - excluir um registro que ainda tem filhos ligados a ele
 * ============================================================================
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
