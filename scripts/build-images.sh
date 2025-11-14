#!/usr/bin/env bash

bash ./scripts/build-app.sh
sbt "api / Docker / publishLocal"
