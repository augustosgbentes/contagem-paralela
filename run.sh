#!/usr/bin/env bash
# Uso:  ./run.sh contar <arquivo.txt> <palavra> [threads]
#       ./run.sh benchmark [--runs 10 --warmup 3 ...]
#       ./run.sh graficos [pasta_resultados]
#       ./run.sh app
set -e
cd "$(dirname "$0")"
CP="out:lib/jocl-2.0.4.jar"
mkdir -p out
javac -encoding UTF-8 -nowarn -cp lib/jocl-2.0.4.jar -d out src/br/unifor/cpc/*.java
JAVA="java -Xmx2g -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp $CP"
cmd="${1:-app}"; shift || true
case "$cmd" in
  contar)    $JAVA br.unifor.cpc.Main "$@" ;;
  benchmark) $JAVA -Djava.awt.headless=true br.unifor.cpc.Benchmark "$@" ;;
  graficos)  $JAVA -Djava.awt.headless=true br.unifor.cpc.ChartGenerator "$@" ;;
  app)       $JAVA br.unifor.cpc.App ;;
  *) echo "Comando desconhecido: $cmd (use contar | benchmark | graficos | app)"; exit 1 ;;
esac
