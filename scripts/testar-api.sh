#!/usr/bin/env bash
# =============================================================================
# testar-api.sh - testa automaticamente os cenários do enunciado
# =============================================================================
# COMO USAR (no VS Code):
#   1. Crie o banco VAZIO e rode a aplicação (botão Run).
#   2. Abra um terminal Git Bash (setinha ao lado do "+" no painel de terminal).
#   3. Rode:  bash scripts/testar-api.sh
#
# Cada linha mostra [OK] ou [FALHOU], o código HTTP esperado e o recebido,
# e logo abaixo o JSON devolvido pela API.
#
# ATENÇÃO: o script CRIA dados e conta os ids a partir de 1. Para rodar de
# novo, apague e recrie o banco e reinicie a aplicação.
# =============================================================================

BASE_URL="${BASE_URL:-http://localhost:8080}"
AUTH="avaliador:senai123"
PASSOU=0
FALHOU=0
RESPOSTA="${TMPDIR:-/tmp}/resposta_api.json"

# Uso: testar "<descrição>" <código esperado> <MÉTODO> <rota> ['<json>'] [credenciais]
#      (passe "" nas credenciais para testar sem login)
testar() {
  local descricao="$1" esperado="$2" metodo="$3" rota="$4" corpo="$5" credenciais="${6-$AUTH}"
  local args=(-s -o "$RESPOSTA" -w "%{http_code}" -X "$metodo" "$BASE_URL$rota")
  [ -n "$credenciais" ] && args+=(-u "$credenciais")
  [ -n "$corpo" ] && args+=(-H "Content-Type: application/json" -d "$corpo")
  local recebido
  recebido=$(curl "${args[@]}")
  if [ "$recebido" == "$esperado" ]; then
    echo "[OK]      $descricao (esperado $esperado, recebido $recebido)"
    PASSOU=$((PASSOU + 1))
  else
    echo "[FALHOU]  $descricao (esperado $esperado, recebido $recebido)"
    FALHOU=$((FALHOU + 1))
  fi
  echo "          resposta: $(cat "$RESPOSTA")"
}

# Confere se um trecho aparece na ÚLTIMA resposta (ex.: um campo calculado)
conferir() {
  local descricao="$1" trecho="$2"
  if grep -q -- "$trecho" "$RESPOSTA"; then
    echo "[OK]      $descricao (contém $trecho)"
    PASSOU=$((PASSOU + 1))
  else
    echo "[FALHOU]  $descricao (esperava encontrar $trecho)"
    FALHOU=$((FALHOU + 1))
  fi
}

# Datas relativas a HOJE (funciona no Git Bash e no Linux): dia +3 -> 2027-03-13
dia() { date -d "+$1 day" +%Y-%m-%d; }

resultado() {
  echo
  echo "===== RESULTADO: $PASSOU passaram, $FALHOU falharam ====="
  [ "$FALHOU" -eq 0 ]
}

# Atalhos para montar os JSONs
vei() { echo "{\"placa\":\"$1\",\"marca\":\"$2\",\"modelo\":\"$3\",\"ano\":$4,\"categoria\":\"$5\",\"valorDiaria\":$6,\"ativo\":$7}"; }
loc() { echo "{\"cliente\":\"$1\",\"cpfCliente\":\"$2\",\"dataInicio\":\"$3\",\"dataFim\":\"$4\",\"veiculoId\":$5}"; }

echo "===== SEGURANÇA ====="
testar "GET /status é público"                     200 GET /status "" ""
testar "Sem credenciais -> 401"                    401 GET /veiculos "" ""
testar "Senha errada -> 401"                       401 GET /veiculos "" "avaliador:errada"
testar "Lista vazia no início"                     200 GET /veiculos
conferir "Coleção vazia"                           '\[\]'

echo; echo "===== VEÍCULOS ====="
testar "Cadastrar veículo 1 (Mercosul)"            201 POST /veiculos "$(vei BRA2E19 Volkswagen Polo 2024 INTERMEDIARIO 150.00 true)"
testar "Cadastrar veículo 2 (placa antiga)"        201 POST /veiculos "$(vei ABC1234 Fiat Mobi 2022 ECONOMICO 100.00 true)"
testar "Cadastrar veículo 3 (INATIVO)"             201 POST /veiculos "$(vei SUV1A23 Jeep Compass 2023 SUV 250.00 false)"
testar "Placa duplicada -> 409"                    409 POST /veiculos "$(vei BRA2E19 Fiat Uno 2020 ECONOMICO 90 true)"
testar "Placa com hífen -> 400"                    400 POST /veiculos "$(vei ABC-1234 Fiat Uno 2020 ECONOMICO 90 true)"
testar "Placa minúscula -> 400"                    400 POST /veiculos "$(vei abc1234 Fiat Uno 2020 ECONOMICO 90 true)"
testar "Categoria inválida -> 400"                 400 POST /veiculos "$(vei XYZ9876 Fiat Uno 2020 MOTO 90 true)"
testar "Ano 1980 -> 400"                           400 POST /veiculos "$(vei XYZ9876 Fiat Uno 1980 ECONOMICO 90 true)"
testar "Ano no futuro (+5) -> 422"                 422 POST /veiculos "$(vei XYZ9876 Fiat Uno $(( $(date +%Y) + 5 )) ECONOMICO 90 true)"
testar "Diária 0 -> 400"                           400 POST /veiculos "$(vei XYZ9876 Fiat Uno 2020 ECONOMICO 0 true)"
testar "Marca vazia -> 400"                        400 POST /veiculos "$(vei XYZ9876 '' Uno 2020 ECONOMICO 90 true)"
testar "Filtro ?categoria=SUV"                     200 GET "/veiculos?categoria=SUV"
conferir "Achou o Compass"                         '"Compass"'
testar "Categoria inválida no filtro -> 400"       400 GET "/veiculos?categoria=MOTO"
testar "Buscar veículo 1"                          200 GET /veiculos/1
testar "Buscar inexistente -> 404"                 404 GET /veiculos/999
testar "Id com letra -> 400"                       400 GET /veiculos/abc

echo; echo "===== LOCAÇÕES ====="
testar "Locação 1: 3 diárias no veículo 1"         201 POST /locacoes "$(loc 'Fernanda Lima' 12345678901 $(dia 10) $(dia 12) 1)"
conferir "3 diárias"                               '"quantidadeDiarias":3'
conferir "Total 450.00"                            '"valorTotal":450.00'
conferir "Status ATIVA"                            '"status":"ATIVA"'
conferir "Veículo resumido"                        '"placa":"BRA2E19"'
testar "Locação 2: 7 diárias no veículo 2"         201 POST /locacoes "$(loc 'Carlos Souza' 98765432100 $(dia 20) $(dia 26) 2)"
conferir "Desconto: 7 x 100 x 0.9 = 630.00"        '"valorTotal":630.00'
testar "Locação 3: mesmo dia = 1 diária"           201 POST /locacoes "$(loc 'Ana Paula' 11122233344 $(dia 5) $(dia 5) 1)"
conferir "1 diária"                                '"quantidadeDiarias":1'

echo; echo "----- conflito (locação 1 vai do dia +10 ao +12) -----"
testar "Começa no dia em que a outra termina -> 409" 409 POST /locacoes "$(loc 'X' 12345678901 $(dia 12) $(dia 14) 1)"
testar "Termina no dia em que a outra começa -> 409" 409 POST /locacoes "$(loc 'X' 12345678901 $(dia 8) $(dia 10) 1)"
testar "Período por dentro -> 409"                 409 POST /locacoes "$(loc 'X' 12345678901 $(dia 11) $(dia 11) 1)"
testar "Período por fora -> 409"                   409 POST /locacoes "$(loc 'X' 12345678901 $(dia 9) $(dia 13) 1)"
testar "Dia seguinte ao fim -> 201 (locação 4)"    201 POST /locacoes "$(loc 'Bruno' 55566677788 $(dia 13) $(dia 14) 1)"
testar "Mesmo período em OUTRO veículo -> 201 (5)" 201 POST /locacoes "$(loc 'Bia' 55566677788 $(dia 10) $(dia 12) 2)"

echo; echo "----- regras -----"
testar "Veículo inativo -> 422"                    422 POST /locacoes "$(loc 'X' 12345678901 $(dia 40) $(dia 41) 3)"
testar "Veículo inexistente -> 404"                404 POST /locacoes "$(loc 'X' 12345678901 $(dia 40) $(dia 41) 999)"
testar "Início no passado -> 422"                  422 POST /locacoes "$(loc 'X' 12345678901 $(dia -1) $(dia 2) 1)"
testar "Fim antes do início -> 422"                422 POST /locacoes "$(loc 'X' 12345678901 $(dia 50) $(dia 49) 1)"
testar "31 diárias -> 422"                         422 POST /locacoes "$(loc 'X' 12345678901 $(dia 60) $(dia 90) 1)"
testar "30 diárias -> 201 (locação 6)"             201 POST /locacoes "$(loc 'Longa' 12345678901 $(dia 100) $(dia 129) 1)"
conferir "30 x 150 x 0.9 = 4050.00"                '"valorTotal":4050.00'
testar "CPF com 10 dígitos -> 400"                 400 POST /locacoes "$(loc 'X' 1234567890 $(dia 40) $(dia 41) 1)"
testar "Sem veiculoId -> 400"                      400 POST /locacoes '{"cliente":"X","cpfCliente":"12345678901","dataInicio":"2030-01-01","dataFim":"2030-01-02"}'
testar "Data inválida (30/02) -> 400"              400 POST /locacoes "$(loc 'X' 12345678901 2030-02-30 2030-03-01 1)"
testar "JSON quebrado -> 400"                      400 POST /locacoes '{"cliente":'

echo; echo "===== CONSULTAS ====="
testar "Listar todas"                              200 GET /locacoes
testar "Filtro ?veiculoId=2"                       200 GET "/locacoes?veiculoId=2"
conferir "Achou o Carlos"                          '"Carlos Souza"'
testar "Filtro ?cpfCliente=55566677788"            200 GET "/locacoes?cpfCliente=55566677788"
conferir "Achou o Bruno"                           '"Bruno"'
testar "Filtro combinado sem resultado"            200 GET "/locacoes?veiculoId=2&cpfCliente=12345678901"
conferir "Coleção vazia"                           '\[\]'
testar "Status inválido -> 400"                    400 GET "/locacoes?status=XYZ"
testar "Buscar locação inexistente -> 404"         404 GET /locacoes/999

echo; echo "----- disponibilidade -----"
testar "Disponíveis dia +10 a +12"                 200 GET "/veiculos/disponiveis?dataInicio=$(dia 10)&dataFim=$(dia 12)"
conferir "Resultado vazio (1 e 2 ocupados, 3 inativo)" '\[\]'
testar "Disponíveis dia +30 a +31"                 200 GET "/veiculos/disponiveis?dataInicio=$(dia 30)&dataFim=$(dia 31)"
conferir "Polo livre"                              '"BRA2E19"'
testar "Faltando dataFim -> 400"                   400 GET "/veiculos/disponiveis?dataInicio=$(dia 30)"
testar "Período invertido -> 422"                  422 GET "/veiculos/disponiveis?dataInicio=$(dia 31)&dataFim=$(dia 30)"
testar "Data mal formatada -> 400"                 400 GET "/veiculos/disponiveis?dataInicio=amanha&dataFim=$(dia 30)"

echo; echo "===== ATUALIZAÇÃO ====="
testar "Atualizar locação 1 (+10..+12 -> +10..+11)" 200 PUT /locacoes/1 "$(loc 'Fernanda Lima' 12345678901 $(dia 10) $(dia 11) 1)"
conferir "Não conflita com ela mesma; 2 diárias"   '"quantidadeDiarias":2'
conferir "Mesmo id"                                '"id":1'
testar "Atualizar para cima da locação 4 -> 409"   409 PUT /locacoes/1 "$(loc 'Fernanda Lima' 12345678901 $(dia 10) $(dia 13) 1)"
testar "Atualizar para veículo inativo -> 422"     422 PUT /locacoes/1 "$(loc 'Fernanda Lima' 12345678901 $(dia 10) $(dia 11) 3)"
testar "Atualizar inexistente -> 404"              404 PUT /locacoes/999 "$(loc 'X' 12345678901 $(dia 40) $(dia 41) 1)"
testar "Mudar diária do veículo 1 para 200"        200 PUT /veiculos/1 "$(vei BRA2E19 Volkswagen Polo 2024 INTERMEDIARIO 200.00 true)"
testar "Locação 4 manteve a diária antiga"         200 GET /locacoes/4
conferir "valorDiaria 150.00"                      '"valorDiaria":150.00'
testar "Placa de outro veículo -> 409"             409 PUT /veiculos/1 "$(vei ABC1234 Volkswagen Polo 2024 INTERMEDIARIO 200.00 true)"

echo; echo "===== FINALIZAÇÃO E CANCELAMENTO ====="
testar "Cancelar locação 2"                        200 PATCH /locacoes/2/cancelamento
conferir "Status CANCELADA"                        '"status":"CANCELADA"'
testar "Cancelar de novo -> 409"                   409 PATCH /locacoes/2/cancelamento
testar "Atualizar cancelada -> 409"                409 PUT /locacoes/2 "$(loc 'Carlos Souza' 98765432100 $(dia 20) $(dia 26) 2)"
testar "Período liberado após cancelamento -> 201" 201 POST /locacoes "$(loc 'Novo' 98765432100 $(dia 20) $(dia 26) 2)"
testar "Finalizar locação 3"                       200 PATCH /locacoes/3/finalizacao
conferir "Status FINALIZADA"                       '"status":"FINALIZADA"'
testar "Finalizar de novo -> 409"                  409 PATCH /locacoes/3/finalizacao
testar "Cancelar finalizada -> 409"                409 PATCH /locacoes/3/cancelamento
testar "Filtro ?status=FINALIZADA"                 200 GET "/locacoes?status=FINALIZADA"
conferir "Achou a Ana"                             '"Ana Paula"'
testar "Finalizar inexistente -> 404"              404 PATCH /locacoes/999/finalizacao
testar "Cancelar com DELETE -> 405"                405 DELETE /locacoes/1/cancelamento

resultado
