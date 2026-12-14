package br.com.senai.locadora.entity;

/*
 * ============================================================================
 *  StatusLocacao   (na base: StatusSolicitacao)
 * ============================================================================
 *   base ATIVA     -> ATIVA       (estado inicial; é a única que "ocupa" o carro)
 *   base CANCELADA -> CANCELADA
 *   base CONCLUIDA -> FINALIZADA
 * ============================================================================
 */
public enum StatusLocacao {
    ATIVA,
    FINALIZADA,
    CANCELADA
}
