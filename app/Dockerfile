FROM ubuntu

RUN apt-get update -y &&\
    apt-get install curl zip unzip -y &&\
    curl -s "https://get.sdkman.io?ci=true" | bash &&\
    curl -fsSL https://deno.land/install.sh | bash -s -- -y

SHELL ["/bin/bash", "-c"]

RUN source "/root/.sdkman/bin/sdkman-init.sh" &&\
    sdk install java &&\
    sdk install sbt

WORKDIR /app
COPY . .

RUN source "/root/.sdkman/bin/sdkman-init.sh" &&\
    source "/root/.deno/env" &&\
    sbt "app / clean;app / compile;app / fastOptJS" &&\
    deno task tw &&\
    deno task build

ENTRYPOINT ["/root/.deno/bin/deno", "run", "-A", "jsr:@std/http/file-server", "./app/dist"]
