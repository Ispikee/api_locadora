package br.com.senai.locadora.exception;

import br.com.senai.locadora.dto.ErroResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * ============================================================================
 *  [FIXO] GlobalExceptionHandler - transforma exceções em respostas HTTP
 * ============================================================================
 *  Copie igual. Não precisa trocar NADA (só o pacote, se mudar o projeto).
 *
 *  COMO FUNCIONA:
 *    @RestControllerAdvice "escuta" as exceções de TODOS os controllers.
 *    Cada @ExceptionHandler(X.class) captura um tipo e devolve um status.
 *    Resultado: nenhum try/catch nos controllers e NENHUMA situação prevista
 *    vira 500 (o enunciado sempre cobra isso).
 *
 *  TABELA (decore esta):
 *    RecursoNaoEncontradoException          -> 404 (não existe)
 *    RegraNegocioException                  -> 422 (viola regra de negócio)
 *    ConflitoException                      -> 409 (conflita com o estado atual)
 *    MethodArgumentNotValidException        -> 400 (@Valid falhou: @NotBlank, @Email...)
 *    HttpMessageNotReadableException        -> 400 (JSON quebrado, tipo errado, data/enum inválido)
 *    MethodArgumentTypeMismatchException    -> 400 (/itens/abc, ?status=XYZ)
 *    MissingServletRequestParameterException-> 400 (parâmetro obrigatório da URL faltando)
 *    DataIntegrityViolationException        -> 409 (o banco recusou: UNIQUE, FK, CHECK)
 *    HttpRequestMethodNotSupportedException -> 405 (método errado na rota)
 *    HttpMediaTypeNotSupportedException     -> 415 (faltou Content-Type: application/json)
 *    NoResourceFoundException               -> 404 (rota não existe)
 *    Exception (qualquer outra)             -> 500 (bug; detalhes só no log)
 *
 *  O 401 (sem login) NÃO passa por aqui: quem responde é o Spring Security.
 * ============================================================================
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ------------------------------------------------------------------
    // Exceções da NOSSA aplicação (lançadas nos services)
    // ------------------------------------------------------------------

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarNaoEncontrado(RecursoNaoEncontradoException ex,
                                                               HttpServletRequest request) {
        return montarResposta(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponseDTO> tratarRegraNegocio(RegraNegocioException ex,
                                                              HttpServletRequest request) {
        return montarResposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request, null);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponseDTO> tratarConflito(ConflitoException ex,
                                                          HttpServletRequest request) {
        return montarResposta(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

    // ------------------------------------------------------------------
    // Exceções lançadas pelo PRÓPRIO SPRING
    // ------------------------------------------------------------------

    /** @Valid falhou. Devolve 400 com a mensagem de cada campo inválido. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacao(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        return montarResposta(HttpStatus.BAD_REQUEST,
                "Dados inválidos. Verifique os campos informados.", request, campos);
    }

    /** JSON mal formado, corpo ausente, tipo errado ("abc" num número), data/enum inválido. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(HttpMessageNotReadableException ex,
                                                               HttpServletRequest request) {
        return montarResposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido ou mal formatado. Verifique o JSON, os tipos dos campos, "
                        + "os valores permitidos e o formato das datas (ex.: 2027-03-10 ou 2027-03-10T14:00:00).",
                request, null);
    }

    /** Parâmetro de rota/consulta com tipo errado: /itens/abc, ?status=XYZ, ?data=10/12/2027. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarTipoParametro(MethodArgumentTypeMismatchException ex,
                                                               HttpServletRequest request) {
        return montarResposta(HttpStatus.BAD_REQUEST,
                "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue(), request, null);
    }

    /** Parâmetro de consulta OBRIGATÓRIO (@RequestParam sem required=false) não enviado. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponseDTO> tratarParametroAusente(MissingServletRequestParameterException ex,
                                                                  HttpServletRequest request) {
        return montarResposta(HttpStatus.BAD_REQUEST,
                "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", request, null);
    }

    /**
     * O BANCO recusou a operação (UNIQUE, FOREIGN KEY ou CHECK).
     * Normalmente o service já verifica antes e lança ConflitoException;
     * isto é uma "segunda barreira" para nunca devolver 500.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDTO> tratarIntegridade(DataIntegrityViolationException ex,
                                                             HttpServletRequest request) {
        return montarResposta(HttpStatus.CONFLICT,
                "A operação viola uma restrição do banco de dados (valor duplicado ou registro relacionado).",
                request, null);
    }

    /** Método HTTP não suportado na rota (ex.: DELETE onde não existe DELETE). */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponseDTO> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex,
                                                                    HttpServletRequest request) {
        return montarResposta(HttpStatus.METHOD_NOT_ALLOWED,
                "Método " + ex.getMethod() + " não é suportado nesta rota.", request, null);
    }

    /** Corpo enviado sem "Content-Type: application/json". */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponseDTO> tratarMediaType(HttpMediaTypeNotSupportedException ex,
                                                           HttpServletRequest request) {
        return montarResposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Envie o corpo como JSON (Content-Type: application/json).", request, null);
    }

    /** Rota inexistente (ex.: GET /coisas). */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponseDTO> tratarRotaInexistente(NoResourceFoundException ex,
                                                                 HttpServletRequest request) {
        return montarResposta(HttpStatus.NOT_FOUND, "Rota não encontrada.", request, null);
    }

    /** Rede de segurança: erro inesperado -> 500, sem expor detalhes técnicos. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarErroInesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return montarResposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado. Tente novamente mais tarde.", request, null);
    }

    // ------------------------------------------------------------------
    // Auxiliar: monta o corpo de erro (evita repetir código)
    // ------------------------------------------------------------------
    private ResponseEntity<ErroResponseDTO> montarResposta(HttpStatus status, String mensagem,
                                                           HttpServletRequest request,
                                                           Map<String, String> campos) {
        ErroResponseDTO corpo = new ErroResponseDTO(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                campos
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
