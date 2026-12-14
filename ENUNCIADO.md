# SIMULADO PRÁTICO 4 — DESENVOLVIMENTO DE API REST

**Tempo da prova:** 2 horas e 30 minutos
**Modalidade:** individual
**Tecnologias:** Java, Spring Boot, Spring Data JPA, Spring Security, Flyway e PostgreSQL

## Situação-problema

Uma locadora de veículos registra suas locações em fichas de papel. Já aconteceu de o mesmo carro ser alugado para dois clientes no mesmo período, de o valor ser calculado errado e de não se saber quais carros estavam livres para uma determinada data.

A locadora necessita de uma API para cadastrar sua frota e gerenciar as locações.

Cada locação deverá estar associada a um único veículo. Um veículo poderá possuir várias locações em períodos diferentes.

O acesso às funcionalidades deverá ser protegido por autenticação básica.

## Dados do veículo

Um veículo deverá possuir:

- identificador numérico gerado pela aplicação;
- placa (padrão antigo `ABC1234` ou Mercosul `ABC1D23`, letras maiúsculas, sem hífen, única na frota);
- marca;
- modelo;
- ano de fabricação;
- categoria;
- valor da diária (valor monetário, duas casas decimais);
- indicação de que o veículo está ativo ou inativo para novas locações.

A categoria deverá aceitar os valores `ECONOMICO`, `INTERMEDIARIO`, `SUV` e `EXECUTIVO`.

## Dados da locação

Uma locação deverá possuir:

- identificador numérico gerado pela aplicação;
- nome do cliente;
- CPF do cliente (11 dígitos numéricos);
- data de início;
- data de término;
- quantidade de diárias;
- valor da diária aplicado;
- valor total;
- status;
- veículo.

As datas de início e término são **dias inteiros** (sem horário), e **ambas** são contadas como diárias: uma locação de 10/03 a 12/03 tem 3 diárias.

O status deverá aceitar os valores `ATIVA`, `FINALIZADA` e `CANCELADA`.

## Requisitos gerais

A solução deverá:

- utilizar Java e Spring Boot;
- disponibilizar uma API REST;
- utilizar PostgreSQL, Spring Data JPA e Flyway;
- utilizar Spring Security com autenticação HTTP Basic;
- possuir camadas de controller, service e repository;
- utilizar entidades para os dados persistidos e DTOs para os dados recebidos e retornados;
- implementar o relacionamento entre veículos e locações;
- validar os dados obrigatórios e aplicar as regras de negócio;
- tratar adequadamente recursos inexistentes e requisições inválidas;
- utilizar corretamente os recursos do protocolo HTTP.

Não será necessário implementar: JWT, cadastro de usuários, cadastro de clientes, documentação OpenAPI, paginação, interface gráfica, exclusão de veículos.

## Inicialização e versionamento do banco

O banco deverá ser criado e evoluído exclusivamente por migrations, funcionando a partir de um banco PostgreSQL vazio, com pelo menos duas migrations versionadas (veículos; depois locações e sua associação com os veículos). A geração automática do Hibernate não poderá ser utilizada.

## Autenticação

```
Usuário: avaliador
Senha: senai123
```

A senha deverá ser codificada adequadamente. A rota de verificação de funcionamento deverá ser pública; todas as demais deverão exigir autenticação.

## Operações da API

A escolha dos métodos HTTP e dos códigos de status faz parte da avaliação.

### 1. Verificar o funcionamento da aplicação

Rota: `/status` — sem autenticação. Resposta: `{ "status": "online" }`

### 2. Cadastrar um veículo

Rota: `/veiculos`

```json
{
  "placa": "BRA2E19",
  "marca": "Volkswagen",
  "modelo": "Polo",
  "ano": 2024,
  "categoria": "INTERMEDIARIO",
  "valorDiaria": 150.00,
  "ativo": true
}
```

Resposta: os mesmos campos acrescidos do `id`.

### 3. Listar os veículos

Rota: `/veiculos` — parâmetro opcional de consulta: `categoria`.

### 4. Listar os veículos disponíveis em um período

Rota: `/veiculos/disponiveis` — parâmetros **obrigatórios** de consulta: `dataInicio` e `dataFim` (formato `AAAA-MM-DD`).

```
/veiculos/disponiveis?dataInicio=2027-03-10&dataFim=2027-03-12
```

Retorna os veículos ativos que não possuem locação `ATIVA` conflitante com o período informado. Se algum parâmetro não for informado ou o período for inválido, a API deverá retornar uma resposta apropriada.

### 5. Buscar um veículo pelo identificador

Rota: `/veiculos/{id}`

### 6. Atualizar um veículo

Rota: `/veiculos/{id}` — corpo igual ao do cadastro. A alteração do valor da diária **não** altera locações já registradas.

### 7. Registrar uma locação

Rota: `/locacoes`

```json
{
  "cliente": "Fernanda Lima",
  "cpfCliente": "12345678901",
  "dataInicio": "2027-03-10",
  "dataFim": "2027-03-12",
  "veiculoId": 1
}
```

Resposta esperada:

```json
{
  "id": 1,
  "cliente": "Fernanda Lima",
  "cpfCliente": "12345678901",
  "dataInicio": "2027-03-10",
  "dataFim": "2027-03-12",
  "quantidadeDiarias": 3,
  "valorDiaria": 150.00,
  "valorTotal": 450.00,
  "status": "ATIVA",
  "veiculo": {
    "id": 1,
    "placa": "BRA2E19",
    "modelo": "Polo"
  }
}
```

### 8. Listar as locações

Rota: `/locacoes` — parâmetros opcionais de consulta (combináveis): `veiculoId`, `status`, `cpfCliente`.

### 9. Buscar uma locação pelo identificador

Rota: `/locacoes/{id}`

### 10. Atualizar uma locação

Rota: `/locacoes/{id}` — corpo igual ao do registro. Recalcula diárias e valores.

### 11. Finalizar uma locação

Rota: `/locacoes/{id}/finalizacao` — sem corpo. Altera o status para `FINALIZADA`.

### 12. Cancelar uma locação

Rota: `/locacoes/{id}/cancelamento` — sem corpo. Altera o status para `CANCELADA`.

## Regras de negócio

**No cadastro e na atualização de veículos:**

- a placa deverá ser única (na atualização, desconsiderando o próprio veículo);
- o ano não poderá ser maior que o ano atual + 1.

**No registro e na atualização de locações:**

- o veículo deverá existir e estar ativo;
- a data de início não poderá ser anterior à data atual;
- a data de término não poderá ser anterior à data de início (início e término no mesmo dia = 1 diária);
- uma locação poderá ter no máximo **30 diárias**;
- o mesmo veículo não poderá ter outra locação `ATIVA` em período conflitante. Como as datas são inclusivas, uma locação que **termina** no dia 12 conflita com outra que **começa** no dia 12;
- a quantidade de diárias, o valor da diária (copiado do veículo no momento do registro) e o valor total deverão ser calculados pela aplicação;
- locações com **7 diárias ou mais** recebem **10% de desconto** no valor total;
- o status inicial deverá ser `ATIVA`;
- na atualização, somente locações `ATIVA` podem ser alteradas, o status deverá ser preservado e a própria locação não deverá ser considerada conflito.

**Na finalização:**

- somente locações `ATIVA` podem ser finalizadas.

**No cancelamento:**

- somente locações `ATIVA` podem ser canceladas;
- uma locação só pode ser cancelada antes da data de início.

## Validações obrigatórias

- placa obrigatória e no formato indicado;
- marca, modelo e categoria obrigatórios;
- ano obrigatório e maior ou igual a 1990;
- valor da diária obrigatório e maior ou igual a 0,01;
- nome do cliente obrigatório;
- CPF obrigatório com 11 dígitos numéricos;
- datas de início e término obrigatórias;
- veículo obrigatório.

## Tratamento de erros

A aplicação deverá tratar, no mínimo: veículo não encontrado; locação não encontrada; placa duplicada; ano inválido; veículo inativo; período inválido; período acima do limite; conflito de datas; mudança de status inválida; cancelamento após o início; parâmetros obrigatórios ausentes; dados obrigatórios não informados; credenciais ausentes ou inválidas.

Situações previstas nos requisitos não deverão resultar em erro interno da aplicação.

## Critérios de avaliação

| Critério | Pontos |
|---|---|
| Arquitetura e separação de responsabilidades | 10 |
| Modelagem das entidades e relacionamento | 15 |
| Migrations e versionamento do banco | 10 |
| Persistência e consultas | 8 |
| Regras de negócio e camada de serviço | 20 |
| API REST e protocolo HTTP | 15 |
| DTOs e validação | 8 |
| Segurança | 10 |
| Qualidade geral e funcionamento | 4 |
| **Total** | **100** |
