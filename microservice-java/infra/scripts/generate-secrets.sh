#!/bin/bash
# Uso: bash scripts/generate-secrets.sh

echo "=== Generador de JWT Secrets ==="
echo ""
echo "ADMIN_JWT_SECRET:"
openssl rand -hex 32
echo ""
echo "PUBLIC_JWT_SECRET (para cuando se implemente):"
openssl rand -hex 32
echo ""
echo "Copia estos valores en tu archivo .env"
echo "NUNCA los commitees al repositorio."
