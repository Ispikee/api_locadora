package br.com.senai.locadora.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Veiculo - entidade PRINCIPAL   (na base: Item)
 * ============================================================================
 *  O QUE MUDOU EM RELAÇÃO À BASE:
 *    - codigo -> placa (única)
 *    - capacidade saiu; entraram marca, modelo, ano
 *    - categoria é um ENUM -> @Enumerated(EnumType.STRING)
 *      (STRING grava "SUV" no banco; ORDINAL gravaria 2 e quebraria se
 *      alguém mudasse a ordem do enum. Use SEMPRE STRING.)
 *    - valorDiaria é dinheiro -> BigDecimal + precision/scale
 *      (iguais ao NUMERIC(10,2) da migration, senão o ddl-auto=validate reclama)
 * ============================================================================
 */
@Entity
@Table(name = "veiculos")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // BIGSERIAL no banco
    private Long id;

    @Column(name = "placa", nullable = false, length = 7, unique = true)
    private String placa;

    @Column(name = "marca", nullable = false, length = 60)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 80)
    private String modelo;

    @Column(name = "ano", nullable = false)
    private Integer ano;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false, length = 20)
    private Categoria categoria;

    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    /** 1 veículo -> N locações. mappedBy = nome do ATRIBUTO em Locacao. */
    @OneToMany(mappedBy = "veiculo")
    private List<Locacao> locacoes = new ArrayList<>();

    /** Construtor vazio: OBRIGATÓRIO para o JPA. */
    public Veiculo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public List<Locacao> getLocacoes() {
        return locacoes;
    }
}
