package br.com.senai.locadora.entity;

/*
 * ============================================================================
 *  Categoria - enum de "tipo" do veículo   (NÃO existe na base)
 * ============================================================================
 *  Quando o enunciado diz "deverá aceitar os valores X, Y, Z" -> enum.
 *  Os valores aqui precisam ser IGUAIS aos do CHECK na migration V1.
 *  No JSON chega como texto ("SUV"). Valor inválido ("MOTO") -> 400
 *  automático (HttpMessageNotReadableException no GlobalExceptionHandler).
 * ============================================================================
 */
public enum Categoria {
    ECONOMICO,
    INTERMEDIARIO,
    SUV,
    EXECUTIVO
}
