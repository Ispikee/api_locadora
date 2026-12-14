package br.com.senai.locadora.exception;

/*
 * ============================================================================
 *  [FIXO] RecursoNaoEncontradoException -> HTTP 404 Not Found
 * ============================================================================
 *  Copie igual. Não precisa trocar NADA.
 *
 *  QUANDO LANÇAR (no service):
 *    - buscou pelo id e não achou (findById(...).orElseThrow(...))
 *    - ex.: "Sala não encontrada", "Livro não encontrado com o id 9"
 *
 *  POR QUE EXCEÇÃO PRÓPRIA:
 *    O service não deve saber de HTTP. Ele só diz "não existe".
 *    Quem transforma isso em 404 é o GlobalExceptionHandler.
 *
 *  POR QUE RuntimeException:
 *    É "não checada": não precisa de "throws" nem de try/catch.
 * ============================================================================
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
