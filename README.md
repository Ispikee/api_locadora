# Simulado 4 — Locadora de Veículos (Veículos e Locações)

API REST para cadastrar a frota de uma locadora e gerenciar locações, com cálculo de valor e consulta de disponibilidade.

**Java 17+ · Spring Boot 3 · Spring Data JPA · Spring Security (HTTP Basic) · Flyway · PostgreSQL**

> 📄 O enunciado completo está em **[ENUNCIADO.md](ENUNCIADO.md)**. Tente resolver sozinho primeiro e use este código para conferir.

---

## O que este simulado treina (diferenças em relação à base)

| Conceito novo | Onde ver |
|---|---|
| **Datas sem hora** (`LocalDate` + coluna `DATE`) | `Locacao`, `V2__...sql` |
| **Conflito INCLUSIVO** para dias inteiros (`<=` e `>=`), diferente do de horários (`<` e `>`) | `LocacaoRepository.existeConflito` |
| **Valores calculados pelo servidor** (diárias, total, desconto) com `BigDecimal` | `LocacaoService.copiarDadosECalcular` |
| **"Foto" do preço**: a locação guarda o valor da diária do dia em que foi feita | `Locacao.valorDiaria`, teste "manteve a diária antiga" |
| **Enum de categoria** no cadastro e como filtro (`?categoria=SUV`) | `Categoria`, `VeiculoController` |
| **Regex de placa** (antiga e Mercosul) e de CPF com `@Pattern` | `VeiculoRequestDTO`, `LocacaoRequestDTO` |
| **Regra que depende da data atual** (ano ≤ ano atual + 1) no service, não no DTO | `VeiculoService.validarAno` |
| **Parâmetros de consulta OBRIGATÓRIOS** (falta → 400) com `@DateTimeFormat` | `VeiculoController.listarDisponiveis` |
| **Subconsulta `NOT EXISTS`** em JPQL | `VeiculoRepository.buscarDisponiveis` |
| **Filtro de texto opcional** com `''` em vez de `null` (pegadinha do PostgreSQL) | `LocacaoRepository.filtrar`, `LocacaoService.listar` |
| Truque do **`idIgnorado = -1`**: um só método de conflito para POST e PUT | `LocacaoService.validarRegras` |

**Tradução da base:** `Item` → `Veiculo` · `Solicitacao` → `Locacao` · `codigo` → `placa` · `capacidade` → *(não tem)* · `ATIVA` → `ATIVA` · `CONCLUIDA` → `FINALIZADA` · `/conclusao` → `/finalizacao`

---

## Resolução: rotas, métodos e códigos

| # | Operação | Método | Rota | Sucesso | Erros possíveis |
|---|---|---|---|---|---|
| 1 | Status | `GET` | `/status` | 200 | — |
| 2 | Cadastrar veículo | `POST` | `/veiculos` | 201 | 400, 409 (placa), 422 (ano) |
| 3 | Listar veículos | `GET` | `/veiculos?categoria=` | 200 | 400 |
| 4 | Veículos disponíveis | `GET` | `/veiculos/disponiveis?dataInicio=&dataFim=` | 200 | 400, 422 |
| 5 | Buscar veículo | `GET` | `/veiculos/{id}` | 200 | 404 |
| 6 | Atualizar veículo | `PUT` | `/veiculos/{id}` | 200 | 400, 404, 409, 422 |
| 7 | Registrar locação | `POST` | `/locacoes` | 201 | 400, 404, 409, 422 |
| 8 | Listar locações | `GET` | `/locacoes?veiculoId=&status=&cpfCliente=` | 200 | 400 |
| 9 | Buscar locação | `GET` | `/locacoes/{id}` | 200 | 404 |
| 10 | Atualizar locação | `PUT` | `/locacoes/{id}` | 200 | 400, 404, 409, 422 |
| 11 | Finalizar | `PATCH` | `/locacoes/{id}/finalizacao` | 200 | 404, 409 |
| 12 | Cancelar | `PATCH` | `/locacoes/{id}/cancelamento` | 200 | 404, 409, 422 |

**Por que finalizar e cancelar são `PATCH`?** Só o status muda; a locação continua existindo para o histórico. `DELETE` apagaria o registro.

---

## Regras de negócio → código → HTTP

| Regra do enunciado | Onde | HTTP |
|---|---|---|
| Placa única | `VeiculoService` → `existsByPlaca` / `existsByPlacaAndIdNot` | 409 |
| Ano ≤ ano atual + 1 | `VeiculoService.validarAno` | 422 |
| Veículo existe / ativo | `VeiculoService.buscarEntidadePorId` / `LocacaoService.validarRegras` | 404 / 422 |
| Início ≥ hoje | `LocacaoService.validarRegras` | 422 |
| Fim ≥ início (mesmo dia = 1 diária) | `LocacaoService.validarRegras` | 422 |
| Máximo de 30 diárias | `LocacaoService.validarRegras` | 422 |
| Conflito com locação `ATIVA` do mesmo veículo | `LocacaoRepository.existeConflito` | 409 |
| Diárias, valor da diária, total e desconto de 10% (≥ 7 diárias) | `LocacaoService.copiarDadosECalcular` | — |
| PUT só em `ATIVA`, sem conflitar consigo mesma | `LocacaoService.atualizar` (passa o próprio `id` como `idIgnorado`) | 409 |
| Finalizar / cancelar só `ATIVA` | `LocacaoService.finalizar` / `cancelar` | 409 |
| Cancelar só antes do início | `LocacaoService.cancelar` | 422 |

### A fórmula do conflito com datas inteiras

Duas locações se cruzam quando `existente.inicio <= novo.fim` **e** `existente.fim >= novo.inicio`.

Com a locação existente de **10 a 12**:

| Nova locação | Conflita? | Por quê |
|---|---|---|
| 12 a 14 | **sim** | o dia 12 é usado pelas duas |
| 8 a 10 | **sim** | o dia 10 é usado pelas duas |
| 11 a 11 | **sim** | está dentro |
| 9 a 13 | **sim** | cobre por fora |
| 13 a 14 | não | começa depois do fim |

Nas **salas** (data e **hora**) a fórmula usa `<` e `>`, porque uma reunião que termina às 14:00 libera a sala para outra que começa às 14:00. Com **dias** isso não acontece: o carro devolvido no dia 12 não pode ser retirado por outro cliente no mesmo dia 12 (pelas regras deste enunciado).

### O cálculo do valor

```
diárias   = DAYS.between(inicio, fim) + 1        (10 a 12 = 2 + 1 = 3)
total     = valorDiaria × diárias
se diárias >= 7: total = total × 0.90
total     = total.setScale(2, HALF_UP)            (arredonda em 2 casas)
```

Exemplo: 7 diárias de R$ 100,00 → 700,00 × 0,90 = **630,00**.

---

## Estrutura

```
src/main/java/br/com/senai/locadora/
├── LocadoraApiApplication.java        [FIXO]
├── config/SecurityConfig.java         [FIXO]
├── controller/  StatusController [FIXO] · VeiculoController · LocacaoController
├── dto/         Veiculo{Request,Response,Resumo} · Locacao{Request,Response} · Erro/Status [FIXO]
├── entity/      Veiculo · Locacao · Categoria · StatusLocacao
├── exception/   [FIXO]
├── repository/  VeiculoRepository · LocacaoRepository
└── service/     VeiculoService · LocacaoService
src/main/resources/db/migration/
├── V1__criar_tabela_veiculos.sql
└── V2__criar_tabela_locacoes.sql
```

---

## Como rodar no VS Code

### 1. Uma vez por computador
- **JDK 17 ou 21**, **PostgreSQL** (com pgAdmin) e **Git** instalados.
- No VS Code, aba **Extensions** (`Ctrl+Shift+X`), instale:
  - **Extension Pack for Java** (Microsoft): obrigatória;
  - **Spring Boot Extension Pack** (VMware/Broadcom): recomendada;
  - **REST Client** (Huachao Mao): para usar o `requisicoes.http`.

### 2. Abrir o projeto
**File → Open Folder...** e escolha a pasta **onde está o `pom.xml`**. Ele precisa aparecer direto na raiz do Explorer (`Ctrl+Shift+E`), sem nenhuma pasta antes. Espere a barra azul de baixo mostrar **`Java: Ready`**; na primeira vez o Maven baixa as dependências e precisa de internet.

### 3. Criar o banco VAZIO
No pgAdmin: **Databases → Create → Database...** → nome `locadora` → **Save**. Ou no Query Tool:

```sql
CREATE DATABASE locadora;
```

**Não crie tabelas:** o Flyway cria tudo ao iniciar a aplicação.

> Se a senha do seu PostgreSQL não for `postgres`, troque o valor depois dos `:` em `spring.datasource.password` no `src/main/resources/application.properties`.

### 4. Rodar
Abra `src/main/java/br/com/senai/locadora/LocadoraApiApplication.java` e clique em **`Run`**, que aparece logo acima do `public static void main` (ou aperte `F5`). No console devem aparecer:

```
Migrating schema "public" to version "1 - ..."
Migrating schema "public" to version "2 - ..."
Successfully applied 2 migrations ...
Tomcat started on port 8080 (http)
```

Teste no navegador: <http://localhost:8080/status> → `{"status":"online"}`

Para **parar**: quadrado vermelho ⏹ no alto da tela (ou `Shift+F5`). Pare sempre antes de rodar de novo; senão aparece *"Port 8080 was already in use"*.

### 5. Testar
- **`requisicoes.http`**: clique em **`Send Request`** acima de cada requisição. Usuário e senha já estão no arquivo (`avaliador` / `senai123`).
- **Teste automático**: com o banco vazio e a aplicação rodando, abra um terminal **Git Bash** (setinha ao lado do **+** no painel de terminal) e rode:

```bash
bash scripts/testar-api.sh
```

- **Zerar o banco** para treinar de novo: pare a aplicação e, no pgAdmin, conectado no banco `postgres`, rode:

```sql
DROP DATABASE locadora;
```

```sql
CREATE DATABASE locadora;
```

### Problemas comuns
| Problema | Solução |
|---|---|
| Não aparece `Run \| Debug` acima do `main` | espere `Java: Ready`; confira a extensão **Extension Pack for Java** |
| Tudo sublinhado de vermelho | `Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → **Restart and delete** |
| `database "locadora" does not exist` | crie o banco (passo 3) |
| `password authentication failed` | ajuste a senha no `application.properties` |
| `Connection refused` (5432) | PostgreSQL desligado: Windows → **Serviços** → `postgresql-x64-...` → **Iniciar** |
| `Migration checksum mismatch` | uma migration foi editada depois de rodar: apague e recrie o banco |
| `Schema-validation: missing table/column` | nome diferente entre a entidade (`@Table`/`@Column`) e a migration |
| `Unsupported Database: PostgreSQL` | falta `flyway-database-postgresql` no `pom.xml` |
| POST/PUT/PATCH retornam 403 | falta `.csrf(csrf -> csrf.disable())` no `SecurityConfig` |
