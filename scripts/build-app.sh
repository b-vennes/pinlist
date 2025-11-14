#!/usr/bin/env bash

docker buildx build \
  -f ./app/Dockerfile \
  --builder cloud-bvennes-primary \
  -t "bvennes/pinlist-app:$PINLIST_VERSION" \
  .
