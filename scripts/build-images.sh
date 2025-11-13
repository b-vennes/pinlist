#!/usr/bin/env bash

docker build -t bvennes/pinlist-app -f ./app/Dockerfile .
sbt "api / Docker / publishLocal"
