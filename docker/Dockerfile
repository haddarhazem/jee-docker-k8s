# =====================================================================
#  Image Docker de l'application JEE (build multi-stage)
#  Construction (depuis la racine du projet) :
#     docker build -f docker/Dockerfile -t jee-app:1.0 .
# =====================================================================

# ---------- Etape 1 : compilation avec Maven -------------------------
# Cette image contient Java + Maven. Elle sert uniquement a produire le .war
# et n'est PAS dans l'image finale.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 1) On copie d'abord le pom.xml seul : les dependances sont telechargees
#    une fois et mises en cache par Docker tant que le pom ne change pas.
COPY app/pom.xml .
RUN mvn -B -q dependency:go-offline

# 2) Pilote JDBC PostgreSQL (sera installe comme module WildFly)
ARG PG_JDBC_VERSION=42.7.15
RUN mvn -B -q dependency:copy \
      -Dartifact=org.postgresql:postgresql:${PG_JDBC_VERSION} \
      -DoutputDirectory=/build/driver \
 && mv /build/driver/postgresql-*.jar /build/driver/postgresql.jar

# 3) Le code source, puis le packaging en ROOT.war
COPY app/src ./src
RUN mvn -B -q package -DskipTests


# ---------- Etape 2 : image d'execution WildFly -----------------------
# Image officielle WildFly (serveur d'application Jakarta EE) sur Java 21.
FROM quay.io/wildfly/wildfly:42.0.0.Final-jdk21

# Version et couleur de l'application, figees dans l'image.
# On construit v1 (bleu) et v2 (vert) pour la demo de mise a jour.
ARG APP_VERSION=1.0
ARG APP_COLOR=#2563eb
ENV APP_VERSION=${APP_VERSION} \
    APP_COLOR=${APP_COLOR}

ENV WILDFLY_HOME=/opt/jboss/wildfly

# Pilote PostgreSQL installe comme module WildFly
COPY --chown=jboss:jboss docker/wildfly/module.xml ${WILDFLY_HOME}/modules/org/postgresql/main/module.xml
COPY --from=build --chown=jboss:jboss /build/driver/postgresql.jar ${WILDFLY_HOME}/modules/org/postgresql/main/postgresql.jar

# Configuration du serveur (datasource) appliquee UNE FOIS au moment du build,
# serveur arrete (mode "embed-server"). On nettoie ensuite les fichiers temporaires.
COPY --chown=jboss:jboss docker/wildfly/configure.cli /tmp/configure.cli
RUN ${WILDFLY_HOME}/bin/jboss-cli.sh --file=/tmp/configure.cli \
 && rm -rf /tmp/configure.cli \
           ${WILDFLY_HOME}/standalone/configuration/standalone_xml_history \
           ${WILDFLY_HOME}/standalone/data \
           ${WILDFLY_HOME}/standalone/log \
           ${WILDFLY_HOME}/standalone/tmp

# Deploiement de l'application : WildFly deploie automatiquement
# tout ce qui se trouve dans standalone/deployments au demarrage.
COPY --from=build --chown=jboss:jboss /build/target/ROOT.war ${WILDFLY_HOME}/standalone/deployments/ROOT.war

USER jboss
EXPOSE 8080

# -b 0.0.0.0 : ecoute sur toutes les interfaces (obligatoire dans un conteneur)
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]
