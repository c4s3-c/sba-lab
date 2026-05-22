#!/bin/bash

mkdir -p infra/postgres/init
mkdir -p infra/scripts

touch infra/.env
touch infra/.env.example
touch infra/docker-compose.yml
touch infra/postgres/init/01_extensions.sql
touch infra/scripts/generate-secrets.sh

echo "Estructura infra/ creada."
