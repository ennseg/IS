#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."
: "${WILDFLY_HOME:?Задайте WILDFLY_HOME - путь к WildFly}"
if [ -f .env ]; then
  set -a
  . ./.env
  set +a
fi
: "${DB_URL:?Задайте DB_URL}"
: "${DB_USER:?Задайте DB_USER}"
: "${DB_PASSWORD:?Задайте DB_PASSWORD}"
cp target/lr1.war "$WILDFLY_HOME/standalone/deployments/"
exec "$WILDFLY_HOME/bin/standalone.sh" "$@"
