FROM sbtscala/scala-sbt:eclipse-temurin-25.0.1_8_1.11.7_3.7.4 AS build-stage-1

WORKDIR /build

COPY . .

RUN <<EOF
sbt "app / clean; app / compile; app / fastOptJS"
EOF

FROM denoland/deno:alpine-2.5.6 AS build-stage-2

WORKDIR /build

COPY --from=build-stage-1 /build /build

RUN <<EOF
deno task tw
deno task build
EOF

FROM denoland/deno:alpine-2.5.6 AS deploy

COPY --from=build-stage-2 /build/app/dist /dist

ENTRYPOINT ["deno", "run", "-A", "jsr:@std/http/file-server", "/dist"]
