#!/bin/sh
set -e

# Auto-convert Render/Railway/Neon style postgres:// or postgresql:// URLs into Spring Boot JDBC properties
if [ -n "$DATABASE_URL" ]; then
  case "$DATABASE_URL" in
    postgres://*|postgresql://*)
      NO_SCHEME="${DATABASE_URL#*://}"
      USERINFO_AND_HOST="${NO_SCHEME%%/*}"
      DB_AND_QUERY="${NO_SCHEME#*/}"
      DB_NAME="${DB_AND_QUERY%%\?*}"

      case "$USERINFO_AND_HOST" in
        *@*)
          USERINFO="${USERINFO_AND_HOST%%@*}"
          HOSTPORT="${USERINFO_AND_HOST#*@}"
          DB_USER="${USERINFO%%:*}"
          DB_PASS="${USERINFO#*:}"
          export DATABASE_USERNAME="${DATABASE_USERNAME:-$DB_USER}"
          export DATABASE_PASSWORD="${DATABASE_PASSWORD:-$DB_PASS}"
          ;;
        *)
          HOSTPORT="$USERINFO_AND_HOST"
          ;;
      esac

      case "$HOSTPORT" in
        *:*)
          export DATABASE_URL="jdbc:postgresql://${HOSTPORT}/${DB_NAME}"
          ;;
        *)
          export DATABASE_URL="jdbc:postgresql://${HOSTPORT}:5432/${DB_NAME}"
          ;;
      esac

      export DATABASE_DRIVER="${DATABASE_DRIVER:-org.postgresql.Driver}"
      export JPA_DIALECT="${JPA_DIALECT:-org.hibernate.dialect.PostgreSQLDialect}"
      ;;
  esac
fi

exec java -Dserver.port="${PORT:-8081}" -jar /app/app.jar
