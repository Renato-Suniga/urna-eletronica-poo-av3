#!/usr/bin/env bash
set -e

echo "============================================================"
echo "  GERANDO EXECUTAVEL COM INTERFACE - URNA ELETRONICA TSE"
echo "============================================================"

rm -rf dist
mkdir -p dist

echo "[1/3] Compilando e empacotando JAR com Maven (inclui Firebase)..."
mvn -q clean package

echo "[2/3] Copiando JAR para a pasta dist..."
cp target/UrnaEletronicaTSE.jar dist/UrnaEletronicaTSE.jar

echo "[3/3] Gerando executavel nativo com jpackage..."
jpackage \
  --type app-image \
  --input dist \
  --dest dist \
  --name UrnaEletronicaTSE \
  --main-jar UrnaEletronicaTSE.jar \
  --main-class br.gov.justicaeleitoral.urna.AplicacaoUrnaEletronica \
  --icon recursos/icone-urna.png \
  --app-version 2.0.0 \
  --vendor "Justica Eleitoral Simulador"

if [ -d "fotos-candidatos" ]; then
    cp -r fotos-candidatos dist/fotos-candidatos
    if [ -d "dist/UrnaEletronicaTSE" ]; then
        cp -r fotos-candidatos dist/UrnaEletronicaTSE/fotos-candidatos
    fi
fi

if [ -f "firebase-chave.json" ]; then
    cp firebase-chave.json dist/firebase-chave.json
    if [ -d "dist/UrnaEletronicaTSE" ]; then
        cp firebase-chave.json dist/UrnaEletronicaTSE/firebase-chave.json
    fi
else
    echo "[AVISO] firebase-chave.json nao encontrado. Copie-o para dist/ antes de executar."
fi

echo "============================================================"
echo "  PRONTO! EXECUTAVEIS GERADOS COM SUCESSO:"
echo "  1) Executavel Nativo: dist/UrnaEletronicaTSE/bin/UrnaEletronicaTSE"
echo "  2) JAR Executavel:    dist/UrnaEletronicaTSE.jar"
echo "  O arquivo firebase-chave.json deve ficar na pasta de execucao."
echo "============================================================"
