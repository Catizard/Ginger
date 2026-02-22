#!/usr/bin/env just --justfile
set dotenv-path := ".env"
set shell := ["bash", "-uc"]

GINGER_VERSION := "0.0.1-SNAPSHOT"
JAR_FILE := "ginger-" + GINGER_VERSION + ".jar"

create-env:
	cp env.template .env

build:
	@echo "[I] Building backend"
	./gradlew -x test bootJar

deploy: build
	@echo "host: ${SERVER_HOST}"
	@echo "[I] Uploading {{JAR_FILE}} to server"
	scp build/libs/{{JAR_FILE}} ${SERVER_HOST}:/${FILE_PATH}
	ssh ${SERVER_HOST} "systemctl restart gingerrush"
