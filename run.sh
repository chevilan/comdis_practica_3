#!/bin/bash

# Script para ejecutar el Servidor o Cliente de CoMDis Práctica 3

echo "=========================================="
echo "CoMDis Práctica 3 - Selector de Ejecución"
echo "=========================================="
echo ""
echo "¿Qué deseas ejecutar?"
echo "1) Servidor RMI"
echo "2) Cliente (Aplicación JavaFX)"
echo "3) Salir"
echo ""
read -p "Selecciona una opción (1-3): " opcion

case $opcion in
    1)
        echo ""
        echo "Iniciando Servidor RMI..."
        echo "=========================================="
        cd "$(dirname "$0")"
        ./gradlew run --args="" --no-daemon -DmainClass=com.example.comdis_practica_3.server.Server
        ;;
    2)
        echo ""
        echo "Iniciando Cliente..."
        echo "=========================================="
        cd "$(dirname "$0")"
        ./gradlew run --no-daemon
        ;;
    3)
        echo "Saliendo..."
        exit 0
        ;;
    *)
        echo ""
        echo "❌ Opción no válida. Por favor, selecciona 1, 2 o 3."
        exit 1
        ;;
esac

