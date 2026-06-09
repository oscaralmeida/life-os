#!/usr/bin/env bash
set -euo pipefail

# Uso:
#   ./switch-java.sh 8
#   ./switch-java.sh 17
#   ./switch-java.sh 21
#
# Observacao:
# - Este script nao altera o Java do sistema (Windows).
# - Ele apenas exporta variaveis na sessao onde o script for executado.
# - Para garantir que vale para o mesmo terminal, rode assim:
#     source ./switch-java.sh 21
#   ou:
#     . ./switch-java.sh 21

declare JAVA8_HOME="C:/Program Files/Java/jdk1.8.0_221"
declare JAVA17_HOME="C:/Program Files/Java/jdk-17"
declare JAVA21_HOME="C:/Program Files/Java/jdk-21"

if [[ $# -ne 1 ]]; then
  echo "Uso: source ./switch-java.sh {8|17|21}"
  exit 1
fi

req="$1"

case "$req" in
  8)
    export JAVA_HOME="$JAVA8_HOME"
    ;;
  17)
    export JAVA_HOME="$JAVA17_HOME"
    ;;
  21)
    export JAVA_HOME="$JAVA21_HOME"
    ;;
  *)
    echo "Versao invalida: $req. Use 8, 17 ou 21."
    exit 1
    ;;
esac

if [[ ! -d "$JAVA_HOME" ]]; then
  echo "Diretorio JAVA_HOME nao encontrado: $JAVA_HOME"
  exit 1
fi

# Atualiza PATH para priorizar o binario do JAVA_HOME atual.
# Remove entradas anteriores de JAVA_HOME para evitar mistura (heuristica simples).
export PATH="$(echo "$PATH" | sed -e "s#${JAVA8_HOME}/bin:##g" -e "s#${JAVA17_HOME}/bin:##g" -e "s#${JAVA21_HOME}/bin:##g" -e "s#${JAVA8_HOME}/bin##g" -e "s#${JAVA17_HOME}/bin##g" -e "s#${JAVA21_HOME}/bin##g")"
export PATH="$JAVA_HOME/bin:$PATH"

echo "JAVA_HOME=$JAVA_HOME"
echo "java -version (verificacao):"
java -version || true

