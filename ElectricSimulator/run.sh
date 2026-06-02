#!/bin/bash
# Compile and run the Electric Charge Simulator
# Usage: ./run.sh

SRC_DIR="src"
OUT_DIR="out"

echo "=== Compilando Simulador de Cargas Eléctricas ==="
mkdir -p "$OUT_DIR"

# Find all .java files
SOURCES=$(find "$SRC_DIR" -name "*.java")

javac -d "$OUT_DIR" $SOURCES

if [ $? -eq 0 ]; then
    echo "Compilación exitosa. Iniciando simulador..."
    java -cp "$OUT_DIR" simulator.Main
else
    echo "ERROR: La compilación falló."
    exit 1
fi
