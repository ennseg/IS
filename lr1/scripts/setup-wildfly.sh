#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."
: "${WILDFLY_HOME:?Задайте WILDFLY_HOME - путь к WildFly}"
mvn -q dependency:copy -Dartifact=org.postgresql:postgresql:42.7.7 -DoutputDirectory=target -Dmdep.stripVersion=true
"$WILDFLY_HOME/bin/jboss-cli.sh" --file=scripts/datasource.cli
