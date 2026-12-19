FROM postgres:16-alpine

ENV POSTGRES_DB=chargedb
ENV POSTGRES_USER=chargeuser
ENV POSTGRES_PASSWORD=chargepass

COPY schema.sql /docker-entrypoint-initdb.d/01-schema.sql

EXPOSE 5432
